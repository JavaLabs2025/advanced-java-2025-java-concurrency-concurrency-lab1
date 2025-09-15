package org.labs;

import java.util.concurrent.locks.ReentrantLock;

public class Spoon extends ReentrantLock implements Comparable<Spoon> {
    private final int id;

    public Spoon(int id) {
        this(id, true);
    }

    public Spoon(int id, boolean fair) {
        super(fair);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    @Override
    public int compareTo(Spoon o) {
        return this.id - o.id;
    }
}
