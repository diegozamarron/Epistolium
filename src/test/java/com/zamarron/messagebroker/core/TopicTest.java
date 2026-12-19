package com.zamarron.messagebroker.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TopicTest {

    @Test
    void add() {
        Message m = new Message(new byte[]{1,2,3,4,5,6,7,8,9});
        Topic topic = new Topic("Test", 6);
        MessageLocation m1 = topic.add(m, "test");
        Message read = topic.read(m1.partition(), m1.offset());
        assertArrayEquals(m.payload(), read.payload());
    }

    @Test
    void testReadOutOfBounds() {
        Message m = new Message(new byte[]{1,2,3,4,5,6,7,8,9});
        Topic topic = new Topic("Test", 6);
        MessageLocation m1 = topic.add(m, "test");
        assertThrows(IndexOutOfBoundsException.class, () -> topic.read(8, m1.offset()));
    }
}