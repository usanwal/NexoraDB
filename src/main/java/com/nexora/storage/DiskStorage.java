package com.nexora.storage;

import com.nexora.graph.Node;
import com.nexora.pagecache.PageId;

import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class DiskStorage {

    private final FileChannel channel;
    private final int pageSize;

    public DiskStorage(Path filePath, int pageSize) throws IOException {
        if (pageSize <= 0) {
            throw new IllegalArgumentException("Page size must be positive");
        }
        this.pageSize = pageSize;

        this.channel = FileChannel.open(
                filePath,
                StandardOpenOption.CREATE,
                StandardOpenOption.READ,
                StandardOpenOption.WRITE
        );
    }

    public void writePage(PageId pageId, ByteBuffer data) throws IOException {
        validateBuffer(data);

        long position = (long) pageId.getPageNumber() * pageSize;

        ByteBuffer buffer = data.duplicate();
        buffer.clear();

        while (buffer.hasRemaining()) {
            int written = channel.write(buffer, position);
            position += written;
        }
    }

    public void readPage(PageId pageId , ByteBuffer buffer) throws IOException {
        if (!readPageIfPresent(pageId, buffer)) {
            throw new EOFException("Page does not exist completely");
        }
    }

    public boolean readPageIfPresent(PageId pageId, ByteBuffer buffer) throws IOException {
        validateBuffer(buffer);
        long offset = pageId.getPageNumber() * pageSize;
        if (channel.size() < offset + pageSize) {
            buffer.clear();
            while (buffer.hasRemaining()) {
                buffer.put((byte) 0);
            }
            buffer.flip();
            return false;
        }

        buffer.clear();
        while (buffer.hasRemaining()) {
            int bytesRead = channel.read(buffer, offset);
            if (bytesRead < 0) {
                throw new EOFException("Page does not exist completely");
            }
            if (bytesRead == 0) {
                continue;
            }
            offset += bytesRead;
        }
        buffer.flip();
        return true;
    }

    public long getMaximumRecordId() throws IOException {
        long maximumId = 0;
        long fileSize = channel.size();
        ByteBuffer idBuffer = ByteBuffer.allocate(Long.BYTES);

        for (long offset = 0;
             offset + StorageConstants.RECORD_SIZE <= fileSize;
             offset += StorageConstants.RECORD_SIZE) {
            idBuffer.clear();
            long readOffset = offset;
            while (idBuffer.hasRemaining()) {
                int bytesRead = channel.read(idBuffer, readOffset);
                if (bytesRead < 0) {
                    break;
                }
                if (bytesRead == 0) {
                    continue;
                }
                readOffset += bytesRead;
            }
            if (idBuffer.hasRemaining()) {
                break;
            }
            idBuffer.flip();
            maximumId = Math.max(maximumId, idBuffer.getLong());
        }
        return maximumId;
    }

        public Node readStore(Node node) throws IOException {
            long fileSize = channel.size();
            for (long pageOffset = 0; pageOffset < fileSize; pageOffset += pageSize) {
                int bytesInPage = (int) Math.min(pageSize, fileSize - pageOffset);
                ByteBuffer pageBuffer = ByteBuffer.allocate(bytesInPage);
                int bytesRead = 0;
                while (pageBuffer.hasRemaining()) {
                    int count = channel.read(pageBuffer, pageOffset + bytesRead);
                    if (count < 0) {
                        break;
                    }
                    if (count == 0) {
                        continue;
                    }
                    bytesRead += count;
                }

                for (int recordOffset = 0;
                     recordOffset + StorageConstants.RECORD_SIZE <= bytesRead;
                     recordOffset += StorageConstants.RECORD_SIZE) {
                    ByteBuffer recordBuffer = pageBuffer.duplicate();
                    recordBuffer.position(recordOffset);
                    recordBuffer.limit(recordOffset + StorageConstants.RECORD_SIZE);
                    Node storedNode = NodeSerializer.read(recordBuffer.slice());
                    if (storedNode.getId() != 0 && node.getName().equals(storedNode.getName())) {
                        return storedNode;
                    }
                }
            }
            return null;
        }


    public void force() throws IOException {
        channel.force(true);
    }

    private void validateBuffer(ByteBuffer buffer) {

        if (buffer.capacity() != pageSize) {
            throw new IllegalArgumentException(
                    "Buffer must be exactly " + pageSize + " bytes");
        }
    }
}