package com.nexora.graph;

public class Node {
    private long id  ;
    private String name ;
    private Property [] properties;
    private long nextId=0;
    private long relationship;

    public long getRelationship() {
        return relationship;
    }

    public void setRelationship(long relationship) {
        this.relationship = relationship;
    }

    public long getNextId() {
        return ++nextId;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Property[] getProperties() {
        return properties;
    }

    public void setProperties(Property[] properties) {
        this.properties = properties;
    }
}