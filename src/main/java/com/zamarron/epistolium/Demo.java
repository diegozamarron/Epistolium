package com.zamarron.epistolium;

import com.zamarron.epistolium.network.BrokerServer;
import com.zamarron.epistolium.network.Consumer;
import com.zamarron.epistolium.network.Producer;

import java.io.IOException;

public class Demo {

    public static void main(String[] args) throws IOException {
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

                producer.createTopic("exampleTopic", 1);
                System.out.println("published: " + producer.publish("exampleTopic", "exampleKey", "exampleMessage"));
                System.out.println("published: " + producer.publish("exampleTopic", "exampleKey", "exampleMessage2"));
                System.out.println("published: " + producer.publish("exampleTopic", "exampleKey", "exampleMessage3"));

            }
            try (Consumer consumer = new Consumer("localhost", brokerServer.getPort(), "exampleTopic", 0)) {

                String line = consumer.read();
                while (line != null) {
                    System.out.println("read: " + line);
                    line = consumer.read();
                }

            }

        }
        finally {
            brokerServer.stop();
        }
    }

}
