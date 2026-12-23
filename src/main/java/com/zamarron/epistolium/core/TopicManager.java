package com.zamarron.epistolium.core;

import java.util.HashMap;
import java.util.Map;

/** Creates topics and looks them up by name. */

public class TopicManager {
    private final Map<String, Topic> topics = new HashMap<>();

    /** Creates a topic using a name and a number of partitions. The partition count must be between 1 and 99; throws an error if a topic already exists. */

    public synchronized void createTopic(String topicName, int partitions) {
        if (partitions < 1) {
            throw new IllegalArgumentException("topic must have at least one partition");
        }
        if(topics.containsKey(topicName)) {
            throw new IllegalArgumentException(topicName + " already exists");
        }
        Topic topic = new Topic(partitions);
        topics.put(topicName, topic);
    }

    /** Returns a topic by name. */

    public synchronized Topic getTopic(String topicName) {
        if(!topics.containsKey(topicName)) {
            throw new IllegalArgumentException(topicName + " does not exist");
        }
        return topics.get(topicName);
    }
}
