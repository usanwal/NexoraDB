package com.nexora.index;

import java.util.List;

public class LeafNode extends BPlusNode{

    private List<IndexEntry> entries;

    private LeafNode next;

    private LeafNode previous;
}
