package com.zamarron.epistolium.network;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class BrokerServerTest {

    @Test
    void producedMessagesAreConsumedInOrder() throws IOException {
        BrokerServer brokerServer = new BrokerServer(0);
        Thread worker = new Thread(() -> {
            try {
                brokerServer.start();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        try {
            worker.start();
            try (Producer producer = new Producer("localhost", brokerServer.getPort())) {
                producer.createTopic("test", 1);
                producer.publish("test", "test", "message1");
                producer.publish("test", "test", "message2");
                producer.publish("test", "test", "message3");
            }
            try (Consumer consumer = new Consumer("localhost", brokerServer.getPort(), "test", 0)) {
                assertEquals("message1", consumer.read());
                assertEquals("message2", consumer.read());
                assertEquals("message3", consumer.read());
                assertNull(consumer.read());
            }
        }
        finally {
            brokerServer.stop();
        }
    }

    @Test
    void idleClientsDontAffectOthers()  throws IOException {
        BrokerServer brokerServer = new BrokerServer(0);
        Thread worker = new Thread(() -> {
            try {
                brokerServer.start();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        try {
            worker.start();
            try (Producer producer = new Producer("localhost", brokerServer.getPort())) {
                try (Producer producer2 = new Producer("localhost", brokerServer.getPort())) {
                    producer2.createTopic("test", 1);
                    producer2.publish("test", "test", "message1");
                }
                try (Consumer consumer = new Consumer("localhost", brokerServer.getPort(), "test", 0)) {
                    assertEquals("message1", consumer.read());
                    assertNull(consumer.read());
                }
            }
        }
        finally {
            brokerServer.stop();
        }
    }

    @Test
    void testStopClosesClients() throws IOException {
        BrokerServer brokerServer = new BrokerServer(0);
        Thread worker = new Thread(() -> {
            try {
                brokerServer.start();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        try {
            worker.start();
            try (Producer producer = new Producer("localhost", brokerServer.getPort())) {
                producer.createTopic("test", 1);
                producer.publish("test", "test", "message1");
            }
            try (Consumer consumer = new Consumer("localhost", brokerServer.getPort(), "test", 0)) {
                assertEquals("message1", consumer.read());
                brokerServer.stop();
                assertTimeoutPreemptively(Duration.ofSeconds(10), () -> {
                    assertThrows(IOException.class, () -> consumer.read());
                });
            }
        }
        finally {
            brokerServer.stop();
        }
    }
}