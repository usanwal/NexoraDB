package com.nexora.pagecache;

import java.nio.ByteBuffer;

public class PageFrame {
    public static final int PAGE_SIZE = 8192;
    private int frameId ;
    private int pinCount;
    private boolean dirty;
    private PageId pageId;
    private final ByteBuffer data;


    public PageFrame(int frameId , int PAGE_SIZE) {
        this.frameId = frameId;
        this.data = ByteBuffer.allocateDirect(PAGE_SIZE);
    }
}
