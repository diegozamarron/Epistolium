package com.zamarron.epistolium.storage;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.zip.CRC32;

public class LogSegment implements AutoCloseable {
    private final RandomAccessFile raf;

    public LogSegment(Path file) throws IOException {
        raf = new RandomAccessFile(file.toFile(), "rw");
    }

    public long append(byte[] payload) throws IOException {
        long position = raf.length();
        ByteBuffer buffer = ByteBuffer.allocate(8 + payload.length);
        CRC32 crc = new CRC32();
        crc.update(payload);
        long checksum =  crc.getValue();
        buffer.putInt(payload.length);
        buffer.putInt((int) checksum);
        buffer.put(payload);
        raf.seek(position);
        raf.write(buffer.array());
        return position;
    }

    public byte[] read(long position) throws IOException {
        raf.seek(position);
        int length = raf.readInt();
        int checksum = raf.readInt();
        byte[] payload = new byte[length];
        raf.readFully(payload);
        CRC32 crc = new CRC32();
        crc.update(payload);
        if (checksum != (int) crc.getValue()) {
            throw new IOException("Checksum mismatch");
        }
        return payload;
    }

    public void close() throws IOException {
        raf.close();
    }

}
