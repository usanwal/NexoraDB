package com.nexora.pagecache;

public class PageCache {
    public static final int PAGE_SIZE = 8192;
    private PageFrame [] frames;

    public PageCache ( int numberOfPages , int pageSize ) {
        frames = new PageFrame[numberOfPages];

        for(int i=0 ; i<numberOfPages ; i++) {
            frames[i] = new PageFrame(i, pageSize);
        }
    }


}
