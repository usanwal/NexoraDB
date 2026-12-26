package com.nexora.transaction;

import com.nexora.graph.Node;
import com.nexora.graph.Property;
import com.nexora.graph.Relationship;
import com.nexora.pagecache.PageCache;
import com.nexora.pagecache.PageFrame;
import com.nexora.pagecache.PageId;
import com.nexora.storage.DiskStorage;
import com.nexora.storage.NodeSerializer;
import com.nexora.storage.RelationshipSerializer;
import com.nexora.storage.StorageEngine;
import com.nexora.storage.StorageConstants;
import com.nexora.utils.NodePageMapper;

import java.io.IOException;
import java.io.EOFException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Transaction {

  private final StorageEngine storageEngine;

  public Transaction(StorageEngine storageEngine) {
    this.storageEngine = storageEngine;
  }

    public Node createNode(String name , Property [] properties) throws IOException {
      Node node = new Node();
      long id = storageEngine.getNodeIdGenerator().nextId();
      node.setId(id);
      node.setName(name);
      node.setProperties(properties);

      System.out.println("Node ID before serialization: " + node.getId());
      System.out.println("Node name before serialization: " + node.getName());

      ByteBuffer byteBuffer = NodeSerializer.write(node );

      ByteBuffer debug = byteBuffer.duplicate();

      System.out.println("Serialized ID: " + debug.getLong());
      System.out.println("Serialized name length: " + debug.getInt());

      long pageId = NodePageMapper.getPageId(id);

      long offset = NodePageMapper.getOffset(id);

      System.out.println("offset is " +offset);

      TransactionLog transactionLog = storageEngine.getTransactionLog();
      long nextLsn= transactionLog.getNextLsn();

      LogRecord logRecord = new LogRecord();
      logRecord.setLsn(nextLsn);
      logRecord.setPageId(pageId);
      logRecord.setNodeId(id);
      logRecord.setOperation("CREATE");
      logRecord.setNodeData(byteBuffer);

      transactionLog.append(logRecord);

      PageCache pageCache = storageEngine.getPageCache();

        PageId pageId1 = new PageId();
        pageId1.setPageNumber(pageId);
        pageId1.setStoreName(StorageConstants.NODE_STORE_NAME);

        PageFrame pageFrame = pageCache.findFrame(pageId1);

        if(pageFrame == null) {
          pageFrame = pageCache.getAvailableFrame();
        }

      ByteBuffer pageBuffer = pageFrame.getData();

      pageBuffer.position((int) offset);
      pageBuffer.put(byteBuffer);

        pageFrame.setDirty(Boolean.TRUE);
        pageFrame.setData(pageBuffer);
        pageFrame.setPinCount(pageFrame.getPinCount()+1);
        pageFrame.setPageLSN(nextLsn);
        pageFrame.setPageId(pageId1);

      return node;
    }

    public Node readByNodeId(long nodeId) throws IOException {
      long pageId = NodePageMapper.getPageId(nodeId);
      long offset = NodePageMapper.getOffset(nodeId);

      PageId pageId1 = createPageId(StorageConstants.NODE_STORE_NAME, pageId);
      PageFrame pageFrame = getPageFrame(pageId1, false);

      ByteBuffer pageBuffer = pageFrame.getData().duplicate();
      pageBuffer.position((int) offset);
      pageBuffer.limit((int) offset + StorageConstants.RECORD_SIZE);

      ByteBuffer nodeBuffer = pageBuffer.slice();
      Node node = NodeSerializer.read(nodeBuffer);
      return node.getId() == nodeId ? node : null;
    }

    public Node readByNode(Node node ) throws IOException {
    Node foundNode = readFromPageCache(node) ;
    if(foundNode == null) {
      System.out.println("reading when not found in page cache");
      foundNode = searchInDisc(node);

    }
    return foundNode;
    }

    private Node searchInDisc(Node node) throws IOException {
    DiskStorage diskStorage = storageEngine.getDiskStorage();
        return diskStorage.readStore(node);
    }

    private Node readFromPageCache(Node node) {
      PageCache pageCache = storageEngine.getPageCache();
      List<PageFrame> pageFrames =  pageCache.getUsedFrames();
      for(PageFrame pageFrame : pageFrames ) {
        PageId cachedPageId = pageFrame.getPageId();
        if (cachedPageId == null
                || !StorageConstants.NODE_STORE_NAME.equals(cachedPageId.getStoreName())) {
          continue;
        }

        ByteBuffer pageBuffer = pageFrame.getData().duplicate();
        for (int offset = 0;
             offset + StorageConstants.RECORD_SIZE <= pageBuffer.limit();
             offset += StorageConstants.RECORD_SIZE) {
          ByteBuffer recordBuffer = pageBuffer.duplicate();
          recordBuffer.position(offset);
          recordBuffer.limit(offset + StorageConstants.RECORD_SIZE);
          Node cachedNode = NodeSerializer.read(recordBuffer.slice());
          if (cachedNode.getId() != 0 && node.getName().equals(cachedNode.getName())) {
            return cachedNode;
          }
        }
      }
      return null;
    }

    public void createRelationship(long startNodeId, long endNodeId, String name)
            throws IOException {
      Node startNode = readByNodeId(startNodeId);
      Node endNode = startNodeId == endNodeId ? startNode : readByNodeId(endNodeId);
      if (startNode == null || endNode == null) {
        throw new IllegalArgumentException("Both relationship endpoints must exist");
      }

      Objects.requireNonNull(name, "Relationship name cannot be null");
      ByteBuffer nameBytes = ByteBuffer.wrap(name.getBytes(StandardCharsets.UTF_8));
      if (nameBytes.remaining() > StorageConstants.RECORD_SIZE - 7 * Long.BYTES - Integer.BYTES) {
        throw new IllegalArgumentException("Relationship names must be at most 4 UTF-8 bytes");
      }

      Relationship newRelationship = new Relationship();
      newRelationship.setId(storageEngine.getRelationshipIdGenerator().getNextId());
      newRelationship.setStartNodeId(startNodeId);
      newRelationship.setEndNodeId(endNodeId);
      newRelationship.setName(name);

      appendToNodeChain(startNode, newRelationship);
      if (startNodeId != endNodeId) {
        appendToNodeChain(endNode, newRelationship);
      }
      saveRelationshipToPageCache(newRelationship, "CREATE_RELATIONSHIP");
    }

    private void appendToNodeChain(Node node, Relationship newRelationship) throws IOException {
      if (node.getRelationship() == 0) {
        node.setRelationship(newRelationship.getId());
        updateNodeInPageCache(node);
        return;
      }

      Relationship tail = traverseToTheLeaf(node.getRelationship(), node.getId());
      setNextRelationshipId(tail, node.getId(), newRelationship.getId());
      setPreviousRelationshipId(newRelationship, node.getId(), tail.getId());
      saveRelationshipToPageCache(tail, "UPDATE_RELATIONSHIP");
    }

    private void saveRelationshipToPageCache(Relationship relationship, String operation)
            throws IOException {
      long pageNumber = NodePageMapper.getPageId(relationship.getId());
      long offset = NodePageMapper.getOffset(relationship.getId());
      PageId pageId = createPageId(StorageConstants.RELATIONSHIP_STORE_NAME, pageNumber);
      ByteBuffer serialized = RelationshipSerializer.write(relationship);
      long lsn = appendLogRecord(operation, relationship.getId(), pageNumber, serialized);
      PageFrame pageFrame = getPageFrame(pageId, true);
      byte[] record = new byte[StorageConstants.RECORD_SIZE];
      serialized.get(record, 0, serialized.remaining());
      ByteBuffer pageBuffer = pageFrame.getData().duplicate();
      pageBuffer.position((int) offset);
      pageBuffer.put(record);
      pageFrame.setDirty(true);
      pageFrame.setPageId(pageId);
      pageFrame.setPageLSN(lsn);
    }

    private void updateNodeInPageCache(Node node) throws IOException {
      long pageNumber = NodePageMapper.getPageId(node.getId());
      long offset = NodePageMapper.getOffset(node.getId());
      PageId pageId = createPageId(StorageConstants.NODE_STORE_NAME, pageNumber);
      ByteBuffer serialized = NodeSerializer.write(node);
      long lsn = appendLogRecord("UPDATE_NODE_RELATIONSHIP_HEAD", node.getId(), pageNumber, serialized);
      PageFrame pageFrame = getPageFrame(pageId, false);
      pageFrame.getData().putLong((int) offset + Long.BYTES, node.getRelationship());
      pageFrame.setDirty(true);
      pageFrame.setPageLSN(lsn);
    }

    private long appendLogRecord(String operation, long recordId, long pageNumber,
                                 ByteBuffer recordData) throws IOException {
      TransactionLog transactionLog = storageEngine.getTransactionLog();
      long lsn = transactionLog.getNextLsn();
      LogRecord logRecord = new LogRecord();
      logRecord.setLsn(lsn);
      logRecord.setPageId(pageNumber);
      logRecord.setNodeId(recordId);
      logRecord.setOperation(operation);
      logRecord.setNodeData(recordData);
      transactionLog.append(logRecord);
      return lsn;
    }

    private Relationship traverseToTheLeaf(long relationshipId, long nodeId) throws IOException {
      Set<Long> visited = new HashSet<>();
      Relationship current = getRelationshipById(relationshipId);
      while (true) {
        if (!visited.add(current.getId())) {
          throw new IllegalStateException("Cycle detected in relationship chain for node " + nodeId);
        }
        long nextId = getNextRelationshipId(current, nodeId);
        if (nextId == 0) {
          return current;
        }
        current = getRelationshipById(nextId);
      }
    }

    private long getNextRelationshipId(Relationship relationship, long nodeId) {
      if (relationship.getStartNodeId() == nodeId
              && relationship.getEndNodeId() == nodeId) {
        return relationship.getNextStartRelId();
      }
      if (relationship.getStartNodeId() == nodeId) {
        return relationship.getNextStartRelId();
      }
      if (relationship.getEndNodeId() == nodeId) {
        return relationship.getNextEndRelId();
      }
      throw new IllegalStateException("Relationship is not linked to node " + nodeId);
    }

    private void setNextRelationshipId(Relationship relationship, long nodeId, long nextId) {
      if (relationship.getStartNodeId() == nodeId
              && relationship.getEndNodeId() == nodeId) {
        relationship.setNextStartRelId(nextId);
        relationship.setNextEndRelId(nextId);
      } else if (relationship.getStartNodeId() == nodeId) {
        relationship.setNextStartRelId(nextId);
      } else if (relationship.getEndNodeId() == nodeId) {
        relationship.setNextEndRelId(nextId);
      } else {
        throw new IllegalStateException("Relationship is not linked to node " + nodeId);
      }
    }

    private void setPreviousRelationshipId(Relationship relationship, long nodeId, long previousId) {
      if (relationship.getStartNodeId() == nodeId
              && relationship.getEndNodeId() == nodeId) {
        relationship.setPrevStartRelId(previousId);
        relationship.setPrevEndRelId(previousId);
      } else if (relationship.getStartNodeId() == nodeId) {
        relationship.setPrevStartRelId(previousId);
      } else if (relationship.getEndNodeId() == nodeId) {
        relationship.setPrevEndRelId(previousId);
      } else {
        throw new IllegalStateException("Relationship is not linked to node " + nodeId);
      }
    }

    private Relationship getRelationshipById(long relationshipId) throws IOException {
      long pageNumber = NodePageMapper.getPageId(relationshipId);
      long offset = NodePageMapper.getOffset(relationshipId);
      PageId pageId = createPageId(StorageConstants.RELATIONSHIP_STORE_NAME, pageNumber);
      PageFrame pageFrame = getPageFrame(pageId, false);
      ByteBuffer pageBuffer = pageFrame.getData().duplicate();
      pageBuffer.position((int) offset);
      pageBuffer.limit((int) offset + StorageConstants.RECORD_SIZE);
      return RelationshipSerializer.read(pageBuffer.slice());
    }

    private PageFrame getPageFrame(PageId pageId, boolean allowNewPage) throws IOException {
      PageCache pageCache = storageEngine.getPageCache();
      PageFrame pageFrame = pageCache.findFrame(pageId);
      if (pageFrame != null) {
        return pageFrame;
      }

      pageFrame = pageCache.getAvailableFrame();
      if (pageFrame == null) {
        throw new IllegalStateException("No free page-cache frame is available");
      }

      boolean pageExists = storageEngine.getDiskStorage(pageId)
              .readPageIfPresent(pageId, pageFrame.getData());
      if (!pageExists && !allowNewPage) {
        throw new EOFException("Page does not exist: " + pageId.getPageNumber());
      }
      pageFrame.setPageId(pageId);
      pageFrame.setPinCount(1);
      pageFrame.setDirty(false);
      return pageFrame;
    }

    private PageId createPageId(String storeName, long pageNumber) {
      PageId pageId = new PageId();
      pageId.setStoreName(storeName);
      pageId.setPageNumber(pageNumber);
      return pageId;
    }
}
