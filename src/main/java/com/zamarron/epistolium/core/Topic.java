package com.zamarron.epistolium.core;

import java.util.ArrayList;

/** Stores partitions and routes each message to one by its key. */

public class Topic {
    private final ArrayList<Partition> partitions;

    /** Initializes a new topic using a partition count. */

    Topic(int partitionCount) {
        partitions = new ArrayList<>(partitionCount);
        for (int i = 0; i < partitionCount; i++) {
            partitions.add(new Partition());
        }
    }

    /** Adds a message to a partition using a key and returns its MessageLocation. */

    public MessageLocation add(Message m, String key){
        int h = key.hashCode();
        int partition = Math.floorMod(h, partitions.size());
        int offset = partitions.get(partition).append(m);
        return new MessageLocation(partition, offset);
    }

    /** Reads a message given a partition number and the message's offset. */

    public Message read(int partitionNum, int offset){
        return partitions.get(partitionNum).read(offset);
    }

    /** Returns the size of a partition given its number. */

    public int getPartitionSize(int partitionNum){
        return partitions.get(partitionNum).getSize();
    }

}
