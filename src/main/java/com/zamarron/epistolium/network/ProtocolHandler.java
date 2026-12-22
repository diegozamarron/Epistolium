package com.zamarron.epistolium.network;

import com.zamarron.epistolium.core.Message;
import com.zamarron.epistolium.core.MessageLocation;
import com.zamarron.epistolium.core.TopicManager;

import java.nio.charset.StandardCharsets;

/** Handles execution of commands and sends replies back. */

public class ProtocolHandler {
    private final TopicManager topicManager;

    /** Creates new ProtocolHandler that takes a TopicManager object. */

    public ProtocolHandler(TopicManager topicManager) {
        this.topicManager = topicManager;
    }

    /** Receives a command as a String then returns a reply. */

    public String reply(String command) {
        try {
            String[] split = command.split(" ");
            if (split[0].equals("create")) {
                if (split.length < 3) {
                    throw new IllegalArgumentException("create needs <topic> <partitions>");
                }
                if (Integer.parseInt(split[2]) > 99){
                    throw new IllegalArgumentException("topic cannot have more than 99 partitions");
                }
                topicManager.createTopic(split[1], Integer.parseInt(split[2]));
                return "success " + split[1] + " " + split[2] + " partitions";
            }
            if (split[0].equals("publish")) {
                if (split.length < 4) {
                    throw new IllegalArgumentException("publish needs <topic> <key> <message>");
                }
                split = command.split(" ", 4);
                Message m = new Message(split[3].getBytes());
                MessageLocation loc = topicManager.getTopic(split[1]).add(m, split[2]);
                return "success " + split[1] + " " + loc.partition() + " " + loc.offset();
            }
            if (split[0].equals("read")) {
                if (split.length < 4) {
                    throw new IllegalArgumentException("read needs <topic> <partition> <offset>");
                }
                if (Integer.parseInt(split[3]) > topicManager.getTopic(split[1]).getPartitionSize(Integer.parseInt(split[2])) - 1) {
                    return "null";
                }
                Message m = topicManager.getTopic(split[1]).read(Integer.parseInt(split[2]), Integer.parseInt(split[3]));
                String message = new String(m.payload(), StandardCharsets.UTF_8);
                return "success " + message;
            }
        }
        catch (Exception e) {
            return "Error: " + e.getMessage();
        }

        return "Error: command not recognized";
    }

}
