package com.nexora.storage;

import com.nexora.pagecache.PageCache;
import com.nexora.pagecache.PageId;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class DiskStorage {

    private final Path databaseDirectory;

    public DiskStorage(Path databaseDirectory) {
        this.databaseDirectory = databaseDirectory;
    }

    public void writePage(PageId pageId, ByteBuffer data)
            throws IOException {

        validateBuffer(data);

        Path filePath = databaseDirectory.resolve(pageId.getStoreName());

        long offset = pageId.getPageNumber() * PageCache.PAGE_SIZE;

        try (FileChannel channel = FileChannel.open(
                filePath,
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.READ)) {

            int bytesWritten = 0;

            while (data.hasRemaining()) {
                int written = channel.write(data, offset + bytesWritten);

                if (written == 0) {
                    continue;
                }

                bytesWritten += written;
            }
        }
    }

    public void readPage(PageId pageId, ByteBuffer destination)
            throws IOException {

        validateBuffer(destination);

        Path filePath = databaseDirectory.resolve(pageId.getStoreName());

        long offset = pageId.getPageNumber() * PageCache.PAGE_SIZE;

        try (FileChannel channel = FileChannel.open(
                filePath,
                StandardOpenOption.READ)) {

            while (destination.hasRemaining()) {

                int bytesRead = channel.read(
                        destination,
                        offset + destination.position());

                if (bytesRead == -1) {
                    throw new IOException("Unexpected end of file while reading page");
                }

                if (bytesRead == 0) {
                    continue;
                }
            }
        }
    }

    private void validateBuffer(ByteBuffer buffer) {

        if (buffer.capacity() != PageCache.PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "Buffer must be exactly " + PageCache.PAGE_SIZE + " bytes");
        }
    }
}