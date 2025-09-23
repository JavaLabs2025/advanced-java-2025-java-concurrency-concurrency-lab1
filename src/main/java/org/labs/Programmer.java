package org.labs;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Programmer implements Runnable {

    private static final Logger logger = Logger.getLogger("Programmer");

    private final Duration talkDuration;

    private final AtomicLong totalEat = new AtomicLong();

    private final List<Waiter> waiters;
    private final Random random;
    private final Plate plate = new Plate();
    private final List<Spoon> spoons;

    public Programmer(Collection<Waiter> waiters, Spoon leftSpoon, Spoon rightSpoon, Random random, Duration talkDuration) {
        if (waiters instanceof List<Waiter> waitersList) {
            this.waiters = waitersList;
        } else {
            this.waiters = List.copyOf(waiters);
        }
        this.talkDuration = talkDuration;
        spoons = leftSpoon.compareTo(rightSpoon) < 0 ?
                List.of(leftSpoon, rightSpoon) :
                List.of(rightSpoon, leftSpoon);
        this.random = random;
    }

    @Override
    public void run() {
        while (!Thread.interrupted()) {
            eat();
            talk();
        }
    }

    public long getTotalEat() {
        return totalEat.get();
    }

    private void eat() {
        switch (plate.getStatus()) {
            case HAVE_FOOD -> {
                synchronized (spoons.get(0)) {
                    synchronized (spoons.get(1)) {
                        boolean consumed = plate.consumeFood();
                        if (consumed) {
                            totalEat.incrementAndGet();
                        }
                    }
                }
            }
            case NO_FOOD -> callWaiter();
            case NO_MORE_FOOD -> Thread.currentThread().interrupt();
            case AWAIT_FOOD -> {}
        }
    }

    private void talk() {
        try {
            Thread.sleep(talkDuration);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void callWaiter() {
        var waiter = waiters.get(random.nextInt(waiters.size()));
        plate.startAwaitFood();
        waiter.bringFood()
                .thenAccept(this::receiveFood)
                .exceptionally(e -> {
                    logger.log(Level.SEVERE, "Fail to bring food", e);
                    throw new CompletionException(e);
                });
    }

    private void receiveFood(boolean isSuccess) {
        if (isSuccess) {
            plate.receiveFood();
        } else {
            plate.noMoreFood();
        }
    }

}
