package com.nexora.utils;

public class RelationshipIdGenerator {
    private long nextId;

    public RelationshipIdGenerator() {
        this(0);
    }

    public RelationshipIdGenerator(long lastIssuedId) {
        this.nextId = lastIssuedId;
    }

    public long getNextId() {
        return ++nextId;
    }

}
