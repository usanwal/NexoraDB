package com.nexora.graph;

public class Relationship {
    private Long id;
    private Long startNodeId;
    private Long endNodeId;

    private Long prevStartRelId = 0L;
    private Long nextStartRelId = 0L;

    private Long prevEndRelId = 0L;
    private Long nextEndRelId = 0L;
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getStartNodeId() {
        return startNodeId;
    }

    public void setStartNodeId(Long startNodeId) {
        this.startNodeId = startNodeId;
    }

    public Long getEndNodeId() {
        return endNodeId;
    }

    public void setEndNodeId(Long endNodeId) {
        this.endNodeId = endNodeId;
    }

    public Long getPrevStartRelId() {
        return prevStartRelId;
    }

    public void setPrevStartRelId(Long prevStartRelId) {
        this.prevStartRelId = prevStartRelId;
    }

    public Long getNextStartRelId() {
        return nextStartRelId;
    }

    public void setNextStartRelId(Long nextStartRelId) {
        this.nextStartRelId = nextStartRelId;
    }

    public Long getPrevEndRelId() {
        return prevEndRelId;
    }

    public void setPrevEndRelId(Long prevEndRelId) {
        this.prevEndRelId = prevEndRelId;
    }

    public Long getNextEndRelId() {
        return nextEndRelId;
    }

    public void setNextEndRelId(Long nextEndRelId) {
        this.nextEndRelId = nextEndRelId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}