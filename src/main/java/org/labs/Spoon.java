package org.labs;

import java.util.concurrent.atomic.AtomicLong;

public class Spoon implements Comparable<Spoon> {

    private static final AtomicLong currentSpoonId = new AtomicLong();

    private final long id;

    public Spoon() {
        this.id = currentSpoonId.getAndIncrement();
    }

    @Override
    public int compareTo(Spoon o) {
        return Long.compare(id, o.id);
    }
}
