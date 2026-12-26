package com.nexora.utils;

import com.nexora.storage.StorageConstants;

public class NodePageMapper {

    private static final int NODES_PER_PAGE =
            StorageConstants.PAGE_SIZE / StorageConstants.RECORD_SIZE;

    public static Long getPageId(Long nodeId) {
        return (nodeId - 1) / NODES_PER_PAGE;
    }

    public static Long getOffset(Long nodeId) {
        return ((nodeId - 1) % NODES_PER_PAGE)
                * StorageConstants.RECORD_SIZE;
    }
}
