package org.labs;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class Spoon {
    private final int spoonIndex;
    private final ReentrantLock lock;

    public Spoon(int spoonIndex) {
        this.spoonIndex = spoonIndex;
        this.lock = new ReentrantLock(true);
    }

    public int getSpoonIndex() {
        return spoonIndex;
    }

    public boolean useWithTimeOut(long timeoutMillis) throws InterruptedException {
        return lock.tryLock(timeoutMillis, TimeUnit.MILLISECONDS);
    }

    public void use() {
        lock.lock();
    }

    public void put() {
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }
}
