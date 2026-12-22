package com.zamarron.epistolium.network;

import com.zamarron.epistolium.core.TopicManager;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProtocolHandlerTest {

    @Test
    void testCreatePublishAndRead(){
        TopicManager topicManager = new TopicManager();
        ProtocolHandler protocolHandler = new ProtocolHandler(topicManager);
        assertEquals("success test 1 partitions", protocolHandler.reply("create test 1"));
        assertEquals("success test 0 0", protocolHandler.reply("publish test key message"));
        assertEquals("success message", protocolHandler.reply("read test 0 0"));
    }

    @Test
    void testCreateExistingTopic() {
        TopicManager topicManager = new TopicManager();
        ProtocolHandler protocolHandler = new ProtocolHandler(topicManager);
        protocolHandler.reply("create test 1");
        assertEquals("Error: test already exists", protocolHandler.reply("create test 1"));
    }

    @Test
    void testPublishMissingTopic() {
        TopicManager topicManager = new TopicManager();
        ProtocolHandler protocolHandler = new ProtocolHandler(topicManager);
        protocolHandler.reply("create test 1");
        assertEquals("Error: fake does not exist", protocolHandler.reply("publish fake key message"));
    }

    @Test
    void testNoMessage() {
        TopicManager topicManager = new TopicManager();
        ProtocolHandler protocolHandler = new ProtocolHandler(topicManager);
        protocolHandler.reply("create test 1");
        protocolHandler.reply("publish test key message");
        assertEquals("null", protocolHandler.reply("read test 0 1"));
    }

    @Test
    void testReadMissingPartition() {
        TopicManager topicManager = new TopicManager();
        ProtocolHandler protocolHandler = new ProtocolHandler(topicManager);
        protocolHandler.reply("create test 1");
        protocolHandler.reply("publish test key message");
        assertEquals("Error: Index 1 out of bounds for length 1", protocolHandler.reply("read test 1 0"));
    }

    @Test
    void testUnrecognizedCommand(){
        TopicManager topicManager = new TopicManager();
        ProtocolHandler protocolHandler = new ProtocolHandler(topicManager);
        assertEquals("Error: command not recognized", protocolHandler.reply("test"));
    }

    @Test
    void testZeroPartitions(){
        TopicManager topicManager = new TopicManager();
        ProtocolHandler protocolHandler = new ProtocolHandler(topicManager);
        assertEquals("Error: topic must have at least one partition", protocolHandler.reply("create test 0"));
    }

    @Test
    void testMoreThan99Partitions(){
        TopicManager topicManager = new TopicManager();
        ProtocolHandler protocolHandler = new ProtocolHandler(topicManager);
        assertEquals("Error: topic cannot have more than 99 partitions", protocolHandler.reply("create test 100"));
        assertEquals("success test 99 partitions", protocolHandler.reply("create test 99"));
    }

    @Test
    void testIncompleteCommand(){
        TopicManager topicManager = new TopicManager();
        ProtocolHandler protocolHandler = new ProtocolHandler(topicManager);
        assertEquals("Error: create needs <topic> <partitions>", protocolHandler.reply("create test"));
        protocolHandler.reply("create test 1");
        assertEquals("Error: publish needs <topic> <key> <message>", protocolHandler.reply("publish test key"));
        assertEquals("Error: read needs <topic> <partition> <offset>", protocolHandler.reply("read test 0"));
    }

}