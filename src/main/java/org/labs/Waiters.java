package org.labs;

import java.util.concurrent.Semaphore;

public class Waiters {
    private final Semaphore semaphore;

    public Waiters(int count) {
        this.semaphore = new Semaphore(count, true);
    }

    public void takeWaiter() throws InterruptedException {
        semaphore.acquire();
    }

    public void letWaiterGo() {
        semaphore.release();
    }
}
