package org.labs.model;

import java.util.concurrent.atomic.AtomicInteger;

public class Kitchen {
    private final AtomicInteger remainingMeals;
    private volatile boolean isOpen = true;

    public Kitchen(int totalMeals) {
        this.remainingMeals = new AtomicInteger(totalMeals);
    }

    public boolean tryTakeMeal() {
        return remainingMeals.getAndUpdate(current -> current > 0 ? current - 1 : current) > 0;
    }

    public boolean hasMeals() {
        return remainingMeals.get() > 0 && isOpen;
    }

    public int getRemainingMeals() {
        return remainingMeals.get();
    }

    public void close() {
        isOpen = false;
    }
}
