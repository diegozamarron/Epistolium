# Epistolium
[![Tests](https://github.com/diegozamarron/Epistolium/actions/workflows/test.yml/badge.svg)](https://github.com/diegozamarron/Epistolium/actions/workflows/test.yml)

Log-based message broker that communicates messages over TCP using a custom protocol. Built as a way to learn Java and networking. Inspired by Kafka.

## Status
- [X] Phase 1: in-memory messaging
- [X] Phase 2: networking
- [x] Phase 3: concurrency
- [ ] Phase 4: persistence
- [ ] Phase 5: reliability
- [ ] Phase 6: benchmarks

## Running it

- Java 25 required
- Command to run tests: `./gradlew test`
- Start the server `./gradlew run`


```java
//How to use Producer class

//Producer(String host, int port) Note: server must already be running or else new Producer fails.
//Producer.createTopic(String topicName, int partitionCount)
//Producer.publish(String topicName, String key, String message) -> MessageLocation

// Creates new Producer object with host "localhost" and port 9092
try (Producer producer = new Producer("localhost", 9092)) { 

        // creates a topic named "exampleTopic" with 1 partition.
        producer.createTopic("exampleTopic", 1);

        // publishes a new message with the content "exampleMessage" under "exampleKey".
        producer.publish("exampleTopic", "exampleKey", "exampleMessage");

        // publish returns a MessageLocation object that stores the offset and partition of the message
        // so it can be located later when needed.

}

//How to use Consumer class

//Note: server must already be running or else new Consumer fails. Starts at offset 0.
//Consumer(String host, int port, String topicName, int partitionNum) 
//Consumer.read() -> String

// Creates new Consumer object with host "localhost", port 9092, topicName "exampleTopic" and partitionNum 0
try (Consumer consumer = new Consumer("localhost", 9092, "exampleTopic", 0)) {
    
        // reads first message in partition 0 of exampleTopic. Returns a String.
        consumer.read(); // returns "exampleMessage"
        
        // reads again, returns null as there is nothing new
        consumer.read(); // returns null

}
```

## Architecture

### Core

- `Message` record containing a byte array.
- `MessageLocation` record containing the partition and offset of a `Message`.
- `Partition` holds messages in order.
- `Topic` has a list of partitions and picks one by key.
- `TopicManager` creates topics and looks them up by name.

### Network

- `ProtocolHandler` turns command lines into replies.
- `BrokerServer` starts a TCP server with a port and passes incoming requests to `ProtocolHandler`.
- `Producer` handles creating topics and publishing messages.
- `Consumer` handles reading from a topic and partition number.

## Protocol

| Client sends| Broker replies|
| ---| ---|
|`create <topic> <partitions>`|`success <topic> <partitions> partitions`|
|`publish <topic> <key> <message>`|`success <topic> <partition> <offset>`|
|`read <topic> <partition> <offset>`|`success <message>` or `null`|
|anything invalid| `Error: <reason>`|

Notes: `<message>` can contain spaces while other fields can't. A read with nothing returns the word `null`. `<partition>` must be between 1 and 99.

## Design decisions

- I elected to make this system a log rather than a queue, as I wanted to preserve old messages in case they need to be read again.
- I opted to have each `Consumer` track its own offset so it can reread from any point.
- I chose a text line protocol as it was easier to debug.
- I chose to have clients run on virtual threads as they cost very little and the program can handle more idle clients.

## Known limitations

- Messages are currently kept in memory so they are lost on restart and never deleted.
- Read messages are not marked or acknowledged.
- `Consumer` starts at 0 each time and never remembers its offset.
- Messages are text only and newlines break the protocol.
- Ordering is per partition and not topic wide.
- A client sending a long line can exhaust memory.
