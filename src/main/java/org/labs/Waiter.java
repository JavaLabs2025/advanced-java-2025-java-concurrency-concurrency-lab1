package org.labs;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;

public class Waiter {

    private final Kitchen kitchen;
    private final AtomicLong deliveredFood = new AtomicLong();

    public Waiter(Kitchen kitchen) {
        this.kitchen = kitchen;
    }

    public long getDeliveredFoodCount() {
        return deliveredFood.get();
    }

    public CompletableFuture<Boolean> bringFood() {
        return CompletableFuture
                .supplyAsync(kitchen::cookFood)
                .thenApply(food -> {
                    if (food) {
                        deliveredFood.incrementAndGet();
                    }
                    return food;
                });
    }

}
