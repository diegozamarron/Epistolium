package com.zamarron.messagebroker.core;

import java.util.ArrayList;
import java.util.List;

public class Partition {
    final private List<Message> messages = new ArrayList<>();

    public int append(Message m){
        messages.add(m);
        return messages.size()-1;
    }

    public Message read(int n){
        return messages.get(n);
    }

    public int getSize(){
        return messages.size();
    }
}
