package com.nexora.transaction;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class TransactionLog {

    private final FileChannel channel;

    private long nextLsn = 0;

    public long getNextLsn() {
        return ++nextLsn;
    }

    public TransactionLog(Path logPath) throws IOException {
        this.channel = FileChannel.open(
                logPath,
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.APPEND
        );
    }

    public void append(LogRecord logRecord) throws IOException {

        ByteBuffer buffer = logRecord.serialize();

        while (buffer.hasRemaining()) {
            channel.write(buffer);
        }

        channel.force(true);
    }
}
