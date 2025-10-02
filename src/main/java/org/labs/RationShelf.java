package org.labs;

import java.util.concurrent.atomic.AtomicLong;

public class RationShelf {
    private final AtomicLong rationleft;

    public RationShelf(long rationleft) {
        this.rationleft = new AtomicLong(rationleft);
    }

    public boolean eatRation() {
        while (true) {
            long curCount = rationleft.get();
            if (curCount <= 0) {
                return false;
            }
            if (rationleft.compareAndSet(curCount, curCount - 1)) {
                return true;
            }
        }
    }

    public AtomicLong getRationleft() {
        return rationleft;
    }
}
