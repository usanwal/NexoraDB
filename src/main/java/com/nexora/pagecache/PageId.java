package com.nexora.pagecache;

import java.util.Objects;

public class PageId {
    private String  storeName;
    private long pageNumber;

    public String getStoreName() {
        return storeName;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public long getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(long pageNumber) {
        this.pageNumber = pageNumber;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof PageId)) {
            return false;
        }

        PageId other = (PageId) obj;

        return pageNumber == other.pageNumber
                && Objects.equals(storeName, other.storeName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(storeName, pageNumber);
    }
}