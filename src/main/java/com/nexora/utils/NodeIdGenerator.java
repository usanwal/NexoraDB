package com.nexora.utils;

public class NodeIdGenerator {

    private long nextId;

    public NodeIdGenerator() {
        this(0);
    }

    public NodeIdGenerator(long lastIssuedId) {
        this.nextId = lastIssuedId;
    }

    public long nextId() {
        return ++nextId;
    }
}