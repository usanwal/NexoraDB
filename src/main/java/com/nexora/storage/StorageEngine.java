package com.nexora.storage;

import com.nexora.pagecache.PageCache;
import com.nexora.pagecache.PageId;
import com.nexora.transaction.TransactionLog;
import com.nexora.utils.NodeIdGenerator;
import com.nexora.utils.RelationshipIdGenerator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class StorageEngine {

    private final PageCache pageCache;
    private final TransactionLog transactionLog;
    private final DiskStorage diskStorage;
    private final DiskStorage relationshipStorage;
    private final NodeIdGenerator nodeIdGenerator;
    private final RelationshipIdGenerator relationshipIdGenerator;

    public StorageEngine() throws IOException {
        this(Path.of("data/node.store"), Path.of("data/txn.log"), 1000);
    }

    public StorageEngine(Path nodeStorePath, Path transactionLogPath, int cacheFrameCount)
            throws IOException {
        this(nodeStorePath,
                nodeStorePath.resolveSibling(StorageConstants.RELATIONSHIP_STORE_NAME),
                transactionLogPath,
                cacheFrameCount);
    }

    public StorageEngine(Path nodeStorePath, Path relationshipStorePath,
                         Path transactionLogPath, int cacheFrameCount) throws IOException {
        createParentDirectory(nodeStorePath);
        createParentDirectory(relationshipStorePath);
        createParentDirectory(transactionLogPath);
        this.pageCache = new PageCache(cacheFrameCount, StorageConstants.PAGE_SIZE);
        this.transactionLog = new TransactionLog(transactionLogPath);
        this.diskStorage = new DiskStorage(nodeStorePath, StorageConstants.PAGE_SIZE);
        this.relationshipStorage = new DiskStorage(relationshipStorePath, StorageConstants.PAGE_SIZE);
        this.nodeIdGenerator = new NodeIdGenerator(this.diskStorage.getMaximumRecordId());
        this.relationshipIdGenerator = new RelationshipIdGenerator(
                this.relationshipStorage.getMaximumRecordId());
    }

    private static void createParentDirectory(Path path) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    public PageCache getPageCache() {
        return pageCache;
    }

    public TransactionLog getTransactionLog() {
        return transactionLog;
    }

    public DiskStorage getDiskStorage() {
        return diskStorage;
    }

    public DiskStorage getDiskStorage(PageId pageId) {
        return switch (pageId.getStoreName()) {
            case StorageConstants.NODE_STORE_NAME -> diskStorage;
            case StorageConstants.RELATIONSHIP_STORE_NAME -> relationshipStorage;
            default -> throw new IllegalArgumentException(
                    "Unknown store: " + pageId.getStoreName());
        };
    }

    public DiskStorage getRelationshipStorage() {
        return relationshipStorage;
    }

    public NodeIdGenerator getNodeIdGenerator() { return nodeIdGenerator ;}

    public RelationshipIdGenerator getRelationshipIdGenerator() { return relationshipIdGenerator ;}
}