package com.nexora.index;

import java.util.List;

public class InternalNode extends BPlusNode{

    private List<String> keys;

    private List<Object> children;
}
