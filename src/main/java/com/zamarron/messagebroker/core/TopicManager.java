package com.zamarron.messagebroker.core;

import java.util.HashMap;
import java.util.Map;

public class TopicManager {
    private final Map<String, Topic> topics = new HashMap<>();

    public void createTopic(String topicName, int partitions) {
        if(topics.containsKey(topicName)) {
            throw new IllegalArgumentException(topicName + " already exists");
        }
        Topic topic = new Topic(topicName, partitions);
        topics.put(topicName, topic);
    }

    public Topic getTopic(String topicName) {
        if(!topics.containsKey(topicName)) {
            throw new IllegalArgumentException(topicName + " does not exist");
        }
        return topics.get(topicName);
    }
}
