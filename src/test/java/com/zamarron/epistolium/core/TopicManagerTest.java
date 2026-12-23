package com.zamarron.epistolium.core;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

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
    void testRaceConditionsForCreatingTopic() {
        // gate that opens when counted down once
        CountDownLatch gate = new CountDownLatch(1);
        List<Thread> threads = new ArrayList<Thread>();
        TopicManager topicManager = new TopicManager();
        Message m = new Message(new byte[]{1,2,3});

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

                }
            });
            threads.add(t);
            t.start();
        }

        // open the gate
        gate.countDown();

        for(Thread t : threads){
            // waits for all threads to finish before checking results

        }


    }

}