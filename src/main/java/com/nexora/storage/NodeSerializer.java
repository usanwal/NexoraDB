package com.nexora.storage;

import com.nexora.graph.Node;

import java.nio.ByteBuffer;
public class NodeSerializer {

    public static ByteBuffer write(Node node) {
        ByteBuffer buffer = ByteBuffer.allocateDirect(StorageConstants.RECORD_SIZE);

        buffer.putLong(node.getId());
        buffer.putLong(node.getRelationship());
        RecordCodec.writeString(buffer, node.getName());

        buffer.flip();
        return buffer;
    }

    public static Node read(ByteBuffer buffer) {
        Node node = new Node();
        long id = buffer.getLong();
        long relationshipId = buffer.getLong();
        String name = RecordCodec.readString(buffer);

        node.setId(id);
        node.setName(name);
        node.setRelationship(relationshipId);

        return node;
    }

}