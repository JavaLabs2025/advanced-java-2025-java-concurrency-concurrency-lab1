package org.labs;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Programmer extends Thread {
    private static final AtomicInteger ID_CNT = new AtomicInteger();

    private final BlockingQueue<Waiter> waiters;
    private final Spoon first;
    private final Spoon second;
    private volatile boolean hasSoup;
    private long ate = 0;

    public Programmer(BlockingQueue<Waiter> waiters, Spoon leftSpoon, Spoon rightSpoon) {
        setName(Programmer.class.getName() + '.' + ID_CNT.incrementAndGet());
        setDaemon(true);
        this.waiters = waiters;
        this.hasSoup = true;
        if (leftSpoon.compareTo(rightSpoon) > 0) {
            this.first = rightSpoon;
            this.second = leftSpoon;
        } else {
            this.first = leftSpoon;
            this.second = rightSpoon;
        }
    }

    @Override
    public void run() {
        while (true) {
            if (hasSoup) {
                eat();
            } else {
                requestMoreSoup();
            }
        }
    }

    public synchronized void addMoreSoup() {
        this.hasSoup = true;
        notify();
    }

    private void eat() {
        first.lock();
        second.lock();
        hasSoup = false;
        if (Main.DEBUG) {
            ate++;
        }
        first.unlock();
        second.unlock();
    }

    private synchronized void requestMoreSoup() {
        try {
            this.waiters.take().requestSoup(this);
            wait();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public long getAte() {
        if (!Main.DEBUG) {
            throw new UnsupportedOperationException("Debug is not enabled!");
        }
        return ate;
    }
}
