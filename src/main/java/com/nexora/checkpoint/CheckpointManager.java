package com.nexora.checkpoint;

import com.nexora.pagecache.PageCache;
import com.nexora.pagecache.PageFrame;
import com.nexora.storage.StorageEngine;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.List;

public class CheckpointManager {

    private final PageCache pageCache;
    private final StorageEngine storageEngine;

    public CheckpointManager(PageCache pageCache, StorageEngine storageEngine) {
        this.pageCache = pageCache;
        this.storageEngine = storageEngine;
    }

    public void flush() throws IOException {

        List<PageFrame> dirtyFrames = pageCache.getDirtyFrames();

        for (PageFrame frame : dirtyFrames) {

            ByteBuffer byteBuffer = frame.getData();

            storageEngine.getDiskStorage(frame.getPageId()).writePage(frame.getPageId(), byteBuffer);
        }

        // Ensure all page writes are persisted
        storageEngine.getDiskStorage().force();
        storageEngine.getRelationshipStorage().force();

        // Mark frames clean only after successful force
        for (PageFrame frame : dirtyFrames) {
            frame.setDirty(false);
        }
    }

    public void emptyPageCache() {
        PageFrame frame;
        while ((frame = pageCache.getNotAvailableFrame()) != null) {
            frame.setPageId(null);
            frame.setDirty(false);
            frame.setPageLSN(0);
            frame.getData().clear();
        }
    }
}