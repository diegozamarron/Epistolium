package com.zamarron.epistolium.core;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class TopicManagerTest {

    @Test
    void createTopic() {
        TopicManager topicManager = new TopicManager();
        topicManager.createTopic("Test", 5);
        topicManager.getTopic("Test");
    }

    @Test
    void createExistingTopic() {
        TopicManager topicManager = new TopicManager();
        topicManager.createTopic("Test", 5);
        assertThrows(IllegalArgumentException.class, () -> topicManager.createTopic("Test", 5));
    }

    @Test
    void getNonExistentTopic() {
        TopicManager topicManager = new TopicManager();
        topicManager.createTopic("Test", 5);
        assertThrows(IllegalArgumentException.class, () -> topicManager.getTopic("Fake"));
    }

    @Test
    void testRaceConditionsForCreatingTopic() throws InterruptedException {
        // thread safe counter
        AtomicInteger success = new AtomicInteger();
        AtomicInteger failure = new AtomicInteger();
        for (int i = 0; i < 500; i++) {
            TopicManager topicManager = new TopicManager();
            // gate that opens when counted down once
            CountDownLatch gate = new CountDownLatch(1);
            List<Thread> threads = new ArrayList<Thread>();

            for(int j = 0; j < 8; j++) {
                // creates inactive thread
                Thread t = Thread.ofVirtual().unstarted(() -> {
                    try {
                        // blocks thread until gate opens
                        gate.await();
                    } catch (InterruptedException e) {
                        return;
                    }
                    // what we are racing
                    try {
                        topicManager.createTopic("Test", 1);
                        success.incrementAndGet();
                    } catch (IllegalArgumentException e) {
                        failure.incrementAndGet();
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
        }

        assertEquals(500, success.get());
        assertEquals(3500, failure.get());

    }

}