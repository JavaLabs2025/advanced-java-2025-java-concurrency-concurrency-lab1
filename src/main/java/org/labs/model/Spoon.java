package org.labs.model;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Spoon {
    private final Lock lock = new ReentrantLock(true);
    private final int id;

    public Spoon(int id) {
        this.id = id;
    }

    public boolean tryAcquire() {
        return lock.tryLock();
    }

    public void acquire() throws InterruptedException {
        lock.lockInterruptibly();
    }

    public void release() {
        lock.unlock();
    }

    public int getId() {
        return id;
    }
}