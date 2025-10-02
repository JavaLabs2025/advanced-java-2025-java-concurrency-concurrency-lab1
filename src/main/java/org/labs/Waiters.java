package org.labs;

import java.util.concurrent.Semaphore;

/**
 * Пулл оффициантов, которых можно занимать для прошения еды
 */
public class Waiters {
    private final Semaphore semaphore;

    public Waiters(int count) {
        this.semaphore = new Semaphore(count, true);
    }

    /**
     * Занять оффицианта
     * @throws InterruptedException
     */
    public void takeWaiter() throws InterruptedException {
        semaphore.acquire();
    }

    /**
     * Освободить оффицианта
     */
    public void letWaiterGo() {
        semaphore.release();
    }
}
