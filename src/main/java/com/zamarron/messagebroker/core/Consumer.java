package com.zamarron.messagebroker.core;

public class Consumer {
    private int offset = 0;
    private final int partitionNum;
    private final Topic topic;

    public Consumer(Topic topic, int partitionNum) {
        this.topic = topic;
        this.partitionNum = partitionNum;
    }

    public Message read(){
        if (offset > topic.getPartitionSize(partitionNum) - 1){
            return null;
        }
        Message m = topic.read(partitionNum, offset);
        offset++;
        return m;
    }
}
