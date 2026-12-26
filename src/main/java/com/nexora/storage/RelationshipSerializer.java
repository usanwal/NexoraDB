package com.nexora.storage;

import com.nexora.graph.Relationship;

import java.nio.ByteBuffer;

public class RelationshipSerializer {

    public static ByteBuffer write(Relationship relationship) {
      ByteBuffer byteBuffer = ByteBuffer.allocateDirect(StorageConstants.RECORD_SIZE);
      byteBuffer.putLong(relationship.getId());
      byteBuffer.putLong(relationship.getStartNodeId());
      byteBuffer.putLong(relationship.getEndNodeId());
      byteBuffer.putLong(relationship.getNextEndRelId());
      byteBuffer.putLong(relationship.getNextStartRelId());
      byteBuffer.putLong(relationship.getPrevEndRelId());
      byteBuffer.putLong(relationship.getPrevStartRelId());

      RecordCodec.writeString(byteBuffer, relationship.getName());
      byteBuffer.flip();
      return byteBuffer;
    }

  public static Relationship read(ByteBuffer buffer) {

    Relationship relationship = new Relationship();

    Long relId = buffer.getLong();
    Long startNodeId = buffer.getLong();
    Long endNodeId =buffer.getLong();
    Long nextEndRelId =buffer.getLong();
    Long nextStartRelId = buffer.getLong();
    Long prevEndRelId = buffer.getLong();
    Long prevStartRelId = buffer.getLong();


    String name = RecordCodec.readString(buffer);

    relationship.setId(relId);
    relationship.setStartNodeId(startNodeId);
    relationship.setEndNodeId(endNodeId);
    relationship.setNextEndRelId(nextEndRelId);
    relationship.setNextStartRelId(nextStartRelId);
    relationship.setPrevEndRelId(prevEndRelId);
    relationship.setPrevStartRelId(prevStartRelId);

    relationship.setName(name);

    return relationship;
  }

}
