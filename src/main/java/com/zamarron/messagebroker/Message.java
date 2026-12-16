package com.zamarron.messagebroker;

public record Message(byte[] payload) {

    public Message {
        payload = payload.clone();
    }

    @Override
    public byte[] payload() {
        return payload.clone();
    }
}
