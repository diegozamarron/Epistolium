package com.zamarron.epistolium.core;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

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

    @Test
    void testConcurrencyForMessages() throws InterruptedException {
        // gate that opens when counted down once
        CountDownLatch gate = new CountDownLatch(1);
        List<Thread> threads = new ArrayList<Thread>();
        Partition test = new Partition();
        Message m = new Message(new byte[]{1,2,3});
        // set to test uniqueness of offsets
        Set<Integer> offsets = ConcurrentHashMap.newKeySet();

        for(int i = 0; i < 8; i++) {
            // creates inactive thread
            Thread t = Thread.ofVirtual().unstarted(() -> {
                try {
                    // blocks thread until gate opens
                    gate.await();
                } catch (InterruptedException e) {
                    return;
                }
                for (int j = 0; j < 1000; j++) {
                    // what we are racing
                    offsets.add(test.append(m));
                }
            });
            threads.add(t);
            t.start();
        }

        // open the gate
        gate.countDown();

        for(Thread t : threads){
            // waits for all threads to finish before checking results
            t.join();
        }

        assertEquals(8000, test.getSize());
        assertEquals(8000, offsets.size());
        for (int k = 0; k < 8000; k++) {
            assertNotNull(test.read(k));
        }

    }
}