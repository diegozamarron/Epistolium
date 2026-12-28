package com.zamarron.epistolium.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class LogSegmentTest {

    @Test
    void testWritingAndReadingBackMessage(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("LogSegmentTest.log");

        try (LogSegment seg = new LogSegment(file)) {
            String msg = "This is a test message";
            byte[] payload = msg.getBytes();
            long pos = seg.append(payload);
            byte[] payload2 = seg.read(pos);
            assertArrayEquals(payload, payload2);
        }
    }

    @Test
    void reopeningFile(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("LogSegmentTest.log");
        String msg = "This is a test message";

        byte[] payload = msg.getBytes();
        long pos;

        try (LogSegment seg = new LogSegment(file)) {
            pos = seg.append(payload);
        }

        try (LogSegment seg = new LogSegment(file)) {
            String msg2 = "test";
            byte[] payload2 = msg2.getBytes();
            seg.append(payload2); // test to see if file really seeks that first message
            byte[] payload3 = seg.read(pos);
            assertArrayEquals(payload, payload3);
        }
    }

    @Test
    void emptyMessage(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("LogSegmentTest.log");

        try (LogSegment seg = new LogSegment(file)) {
            String msg = "";
            byte[] payload = msg.getBytes();
            long pos = seg.append(payload);
            byte[] payload2 = seg.read(pos);
            assertArrayEquals(payload, payload2);
        }
    }

    @Test
    void fileSize(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("LogSegmentTest.log");

        try (LogSegment seg = new LogSegment(file)) {
            byte[] payload = new byte[] {1, 2};
            byte[] payload2 = new byte[] {1, 2, 3, 4, 5};
            byte[] payload3 = new byte[] {};
            seg.append(payload);
            seg.append(payload2);
            seg.append(payload3);
        }
        assertEquals(31, Files.size(file));
    }

    @Test
    void corruptedFile(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("LogSegmentTest.log");

        try (LogSegment seg = new LogSegment(file)) {
            String msg = "This is a test message";
            byte[] payload = msg.getBytes();
            long pos = seg.append(payload);
            RandomAccessFile raf = new RandomAccessFile(file.toFile(), "rw");
            raf.seek(7);
            raf.write(raf.read() + 1);
            raf.close();
            assertThrows(IOException.class, () -> seg.read(pos));
        }
    }

}