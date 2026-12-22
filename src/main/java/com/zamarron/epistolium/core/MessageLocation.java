package com.zamarron.epistolium.core;

/** Holds the partition and offset of a message. */

public record MessageLocation(int partition, int offset) {
}
