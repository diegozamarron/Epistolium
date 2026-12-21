package com.zamarron.epistolium.core;

public record Message(byte[] payload) {

    public Message {
        payload = payload.clone();
    }

    @Override
    public byte[] payload() {
        return payload.clone();
    }
}
