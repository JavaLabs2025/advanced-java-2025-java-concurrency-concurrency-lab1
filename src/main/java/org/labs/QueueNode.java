package org.labs;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicLong;

public final class QueueNode {
    final long hunger;
    final long placeInQ;
    final CountDownLatch latch = new CountDownLatch(1);
    volatile boolean isReleased;

    QueueNode(long eaten, AtomicLong qOrder) {
        this.hunger = eaten;
        this.placeInQ = qOrder.getAndIncrement();
    }
}
