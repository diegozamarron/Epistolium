package com.zamarron.epistolium.core;

/** Encapsulates a byte array and copies it to prevent modification. */

public record Message(byte[] payload) {

    public Message {
        payload = payload.clone();
    }

    @Override
    public byte[] payload() {
        return payload.clone();
    }
}
