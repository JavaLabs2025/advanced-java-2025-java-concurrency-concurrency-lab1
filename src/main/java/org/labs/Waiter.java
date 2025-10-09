package org.labs;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

public class Waiter extends Thread {
    private final static Logger LOG = Logger.getLogger(Waiter.class.getName());
    private final static AtomicInteger ID_CNT = new AtomicInteger();
    private final BlockingQueue<Programmer> waitingProgrammers = new SynchronousQueue<>();
    private final AtomicInteger portionLeft;
    private final BlockingQueue<Waiter> waiters;
    private int delivered = 0;

    public Waiter(AtomicInteger portionLeft, BlockingQueue<Waiter> waiters) {
        setName(Waiter.class.getName() + '.' + ID_CNT.incrementAndGet());
        this.portionLeft = portionLeft;
        this.waiters = waiters;
    }

    @Override
    public void run() {
        while (true) {
            try {
                Programmer programmer = waitingProgrammers.take();
                if (tryToTakeSoup()) {
                    programmer.addMoreSoup();
                    if (Main.DEBUG) {
                        delivered++;
                    }
                } else {
                    LOG.info("Официант покинул работу");
                    return;
                }
                waiters.put(this);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void requestSoup(Programmer programmer) throws InterruptedException {
        waitingProgrammers.put(programmer);
    }

    private boolean tryToTakeSoup() {
        while (true) {
            int currentPortionsLeft = portionLeft.get();
            if (currentPortionsLeft <= 0) {
                return false;
            }
            if (portionLeft.compareAndSet(currentPortionsLeft, currentPortionsLeft - 1)) {
                return true;
            }
        }
    }
}
