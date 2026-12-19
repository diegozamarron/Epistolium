package com.zamarron.messagebroker.core;

import java.util.ArrayList;

public class Topic {
    private final String name;
    private final ArrayList<Partition> partitions;

    Topic(String name, int count) {
        this.name = name;
        partitions = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            partitions.add(new Partition());
        }
    }

    public MessageLocation add(Message m, String key){
        int h = key.hashCode();
        int partition = Math.floorMod(h, partitions.size());
        int offset = partitions.get(partition).append(m);
        return new MessageLocation(partition, offset);
    }

    public Message read(int partitionNum, int offset){
        return partitions.get(partitionNum).read(offset);
    }

    public int getPartitionSize(int partitionNum){
        return partitions.get(partitionNum).getSize();
    }

}
