package com.nexora.storage;

public final class StorageConstants {

    private StorageConstants() {}

    public static final int PAGE_SIZE = 4096;

    public static final String NODE_STORE_NAME = "node.store";
    public static final String RELATIONSHIP_STORE_NAME = "relationship.store";

    public static final int RECORD_SIZE = 64;

    /** Kept as an alias for callers that use the node-specific name. */
    public static final int NODE_RECORD_SIZE = RECORD_SIZE;

    public static final int NODES_PER_PAGE =
            PAGE_SIZE / RECORD_SIZE;
}