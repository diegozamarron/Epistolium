package com.zamarron.messagebroker.core;

public record MessageLocation(int partition, int offset) {
}
