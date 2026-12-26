package com.nexora.pagecache;

import com.nexora.storage.StorageConstants;

import java.util.ArrayList;
import java.util.List;

public class PageCache {
    public static final int PAGE_SIZE = StorageConstants.PAGE_SIZE;
    private PageFrame [] frames;

    public PageCache ( int numberOfPages , int pageSize ) {
        frames = new PageFrame[numberOfPages];
        for(int i=0 ; i<numberOfPages ; i++) {
            frames[i] = new PageFrame(i, pageSize);
        }
    }

    public PageFrame findFrame(PageId pageId) {
        for (PageFrame frame : frames) {
            if (frame.getPageId() != null &&
                    frame.getPageId().equals(pageId)) {
                return frame;
            }
        }
        return null;
    }

    public PageFrame getAvailableFrame() {
        for (PageFrame frame : frames) {
            if (frame.getPageId() == null) {
                return frame;
            }
        }
        return null;
    }

    public PageFrame getNotAvailableFrame() {
        for (PageFrame frame : frames) {
            if (frame.getPageId() != null) {
                return frame;
            }
        }
        return null;
    }

    public List<PageFrame> getDirtyFrames() {

        System.out.println("inside dirty frames");

        List<PageFrame> dirtyFrames = new ArrayList<>();

        for (PageFrame frame : frames) {
            if (frame.isDirty()) {
                dirtyFrames.add(frame);
            }
        }
        System.out.println("found dirty frames" +dirtyFrames.size());

        return dirtyFrames;
    }

    public List<PageFrame> getUsedFrames() {

        System.out.println("inside used frames");

        List<PageFrame> usedFrames = new ArrayList<>();

        for (PageFrame frame : frames) {
            if (frame.getPageId() != null ) {
                usedFrames.add(frame);
            }
        }
        System.out.println("found used frames" +usedFrames.size());

        return usedFrames;
    }
}
