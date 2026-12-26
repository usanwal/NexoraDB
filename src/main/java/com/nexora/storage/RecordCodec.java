package com.nexora.storage;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

final class RecordCodec {

    private RecordCodec() {
    }

    static void writeString(ByteBuffer buffer, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > buffer.remaining() - Integer.BYTES) {
            throw new IllegalArgumentException("UTF-8 value does not fit in the record");
        }
        buffer.putInt(bytes.length);
        buffer.put(bytes);
    }

    static String readString(ByteBuffer buffer) {
        if (buffer.remaining() < Integer.BYTES) {
            throw new IllegalArgumentException("Record is missing the string length");
        }

        int length = buffer.getInt();
        if (length < 0 || length > buffer.remaining()) {
            throw new IllegalArgumentException("Invalid UTF-8 field length: " + length);
        }

        byte[] bytes = new byte[length];
        buffer.get(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
