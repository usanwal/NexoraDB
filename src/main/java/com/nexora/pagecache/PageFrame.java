package com.nexora.pagecache;

import com.nexora.storage.StorageConstants;

import java.nio.ByteBuffer;

public class PageFrame {
    public static final int PAGE_SIZE = StorageConstants.PAGE_SIZE;
    private int frameId ;
    private int pinCount;
    private boolean dirty;
    private PageId pageId;
    private  ByteBuffer data;
    private long pageLSN;
    private String storeType;

    public String getStoreType() {
        return storeType;
    }

    public void setStoreType(String storeType) {
        this.storeType = storeType;
    }

    public long getPageLSN() {
        return pageLSN;
    }

    public void setPageLSN(long pageLSN) {
        this.pageLSN = pageLSN;
    }

    public int getFrameId() {
        return frameId;
    }

    public void setFrameId(int frameId) {
        this.frameId = frameId;
    }

    public int getPinCount() {
        return pinCount;
    }

    public void setPinCount(int pinCount) {
        this.pinCount = pinCount;
    }

    public boolean isDirty() {
        return dirty;
    }

    public void setDirty(boolean dirty) {
        this.dirty = dirty;
    }

    public ByteBuffer getData() {
        return data;
    }

    public void setData(ByteBuffer data) {
        this.data=data;
    }

    public PageId getPageId() {
        return pageId;
    }

    public void setPageId(PageId pageId) {
        this.pageId = pageId;
    }

    public PageFrame(int frameId , int PAGE_SIZE) {
        this.frameId = frameId;
        this.data = ByteBuffer.allocateDirect(PAGE_SIZE);
    }
}
