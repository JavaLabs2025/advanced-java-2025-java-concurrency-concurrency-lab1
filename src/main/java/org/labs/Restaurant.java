package org.labs;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Restaurant {
    private final Table table;
    private final AtomicInteger portionsLeft;
    private final BlockingQueue<Waiter> waitersQueue;

    public Restaurant(int programmersCnt, int waitersCnt, int portions, boolean fairLock) {
        this.portionsLeft = new AtomicInteger(portions - programmersCnt);
        this.waitersQueue = new ArrayBlockingQueue<>(waitersCnt, fairLock);
        for (int i = 0; i < waitersCnt; i++) {
            try {
                this.waitersQueue.put(new Waiter(this.portionsLeft, this.waitersQueue));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        this.table = new Table(this.waitersQueue, programmersCnt, fairLock);
    }

    public void start() {
        for (Waiter waiter : waitersQueue) {
            waiter.start();
        }
        table.start();
    }

    public void join() {
        while (portionsLeft.get() > 0) ;
    }

    public double getUnfairness() {
        return table.getUnfairness();
    }
}
