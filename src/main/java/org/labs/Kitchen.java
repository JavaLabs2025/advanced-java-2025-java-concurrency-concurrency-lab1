package org.labs;

import java.util.concurrent.atomic.AtomicLong;

public class Kitchen {

    private final AtomicLong foodPortions;

    public Kitchen(long foodPortionCount) {
        this.foodPortions = new AtomicLong(foodPortionCount);
    }

    public boolean cookFood() {
        return foodPortions.getAndDecrement() > 0;
    }

}
