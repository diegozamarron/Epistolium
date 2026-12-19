package com.zamarron.messagebroker.core;

import org.junit.jupiter.api.Test;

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

}