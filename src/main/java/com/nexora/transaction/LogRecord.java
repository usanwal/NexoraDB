package com.nexora.transaction;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.sql.SQLOutput;

public class LogRecord {

    private long lsn;
    private String operation;
    private long nodeId;
    private long pageId;
    private long offset;
    private ByteBuffer nodeData;


    public ByteBuffer serialize() {

        byte[] operationBytes =
                operation.getBytes(StandardCharsets.UTF_8);

        ByteBuffer data = nodeData.duplicate();

        int dataLength = data.remaining();
        int operationLength = operationBytes.length;

        int totalSize =
                Long.BYTES +       // LSN
                        Long.BYTES +    // Page ID
                        Long.BYTES +    // Node ID
                        Integer.BYTES + operationLength +
                        Integer.BYTES + dataLength;

        ByteBuffer buffer = ByteBuffer.allocate(totalSize);

        System.out.println("lsn "+lsn + " pageId" +pageId + " nodeId" +nodeId);
        buffer.putLong(lsn);
        buffer.putLong(pageId);
        buffer.putLong(nodeId);

        buffer.putInt(operationLength);
        buffer.put(operationBytes);

        buffer.putInt(dataLength);
        buffer.put(data);

        buffer.flip();

        System.out.println("buffer " + buffer.toString());

        return buffer;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public long getLsn() {
        return lsn;
    }

    public void setLsn(long lsn) {
        this.lsn = lsn;
    }

    public Long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public long getPageId() {
        return pageId;
    }

    public void setPageId(long pageId) {
        this.pageId = pageId;
    }

    public long getOffset() {
        return offset;
    }

    public void setOffset(long offset) {
        this.offset = offset;
    }

    public ByteBuffer getNodeData() {
        return nodeData;
    }

    public void setNodeData(ByteBuffer nodeData) {
        this.nodeData = nodeData;
    }
}
