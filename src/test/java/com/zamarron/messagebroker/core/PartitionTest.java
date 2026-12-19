package com.zamarron.messagebroker.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class  PartitionTest {

    @Test
    void append() {
        Partition test = new Partition();
        Message m = new Message(new byte[]{1,2,3});
        assertEquals(0, test.append(m));
        assertEquals(1, test.append(m));

    }

    @Test
    void read() {
        Partition test = new Partition();
        Message m = new Message(new byte[]{1,2,3});
        Message m1 = new Message(new byte[]{1,2,4});
        test.append(m);
        test.append(m1);
        assertEquals(m, test.read(0));
        assertEquals(m1, test.read(1));
    }

    @Test
    void testOutOfBounds(){
        Partition test = new Partition();
        Message m = new Message(new byte[]{1,2,3});
        test.append(m);
        assertThrows(IndexOutOfBoundsException.class, () -> test.read(1));
    }
}