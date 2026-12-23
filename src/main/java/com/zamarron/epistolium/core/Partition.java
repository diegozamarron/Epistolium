package com.zamarron.epistolium.core;

import java.util.ArrayList;
import java.util.List;

/** Stores messages in the order they arrive. */

public class Partition {
    final private List<Message> messages = new ArrayList<>();

    /** Adds a message and returns the offset it was stored at. */
    public synchronized int append(Message m){
        messages.add(m);
        return messages.size()-1;
    }

    /** Returns a Message given its offset. */
    public synchronized Message read(int n){
        return messages.get(n);
    }

    /** Returns the number of messages it has. */
    public synchronized int getSize(){
        return messages.size();
    }
}
