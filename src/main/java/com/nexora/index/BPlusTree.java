package com.nexora.index;

public class BPlusTree {
    private BPlusNode root;

    private final int maxKeys;

    public BPlusTree(int maxKeys) {
        this.maxKeys = maxKeys;
    }

}
