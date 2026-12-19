package com.zamarron.messagebroker.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConsumerTest {

    @Test
    void read() {
        byte[] testArray = {1,2,3};
        Message m = new Message(testArray);
        Topic test = new Topic("test", 1);
        Consumer consumer = new Consumer(test, 0);
        test.add(m, "test");
        assertArrayEquals(m.payload(), consumer.read().payload());
    }

    @Test
    void readingNullMessage() {
        byte[] testArray = {1,2,3};
        Message m = new Message(testArray);
        Topic test = new Topic("test", 1);
        Consumer consumer = new Consumer(test, 0);
        test.add(m, "test");
        consumer.read().payload();
        assertNull(consumer.read());
    }

    @Test
    void readingNullPartiton() {
        byte[] testArray = {1,2,3};
        Message m = new Message(testArray);
        Topic test = new Topic("test", 1);
        Consumer consumer = new Consumer(test, 1);
        test.add(m, "test");
        assertThrows(IndexOutOfBoundsException.class, () -> consumer.read());
    }
}