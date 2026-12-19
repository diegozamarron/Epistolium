package com.zamarron.messagebroker.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MessageTest {

    @Test
    void changingOriginalArrayDoesNotAffectMessage() {
        byte[] testArray = {1,2,3};
        Message testMessage = new Message(testArray);
        testArray[0] = 99;
        assertArrayEquals(new byte[]{1, 2, 3}, testMessage.payload());

    }

    @Test
    void changingReturnedArrayDoesNotAffectMessage() {
        byte[] testArray = {1,2,3};
        Message testMessage = new Message(testArray);
        byte[] testArray2 = testMessage.payload();
        testArray2[0] = 99;
        assertArrayEquals(testArray, testMessage.payload());
    }

}