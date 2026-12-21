package com.zamarron.epistolium.network;

import org.junit.jupiter.api.Test;

import java.io.IOException;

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
}