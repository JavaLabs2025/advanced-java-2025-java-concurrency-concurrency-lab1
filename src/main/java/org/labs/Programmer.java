package org.labs;

import java.util.Random;
import java.util.concurrent.atomic.LongAdder;

public class Programmer implements Runnable {
    private final Spoon leftSpoon;
    private final Spoon rightSpoon;
    private final RationShelf rs;
    private final Waiters w;
    private final TaskStatic ts;
    private final Random r;
    private final LongAdder stats;
    private volatile boolean running = true;

    public Programmer(
            Spoon leftSpoon,
            Spoon rightSpoon,
            RationShelf rationShelf,
            Waiters waiters,
            TaskStatic taskStatic,
            LongAdder stats
    ) {
        this.leftSpoon = leftSpoon;
        this.rightSpoon = rightSpoon;
        this.rs = rationShelf;
        this.w = waiters;
        this.ts = taskStatic;
        this.stats = stats;
        this.r = new Random();
    }

    @Override
    public void run() {
        while (running) {
            try {
                talkAboutTeachers();

                TwoSpoons sp = checkSpoons();
                boolean gotSecond = acquireSpoonsOrBackoff(sp);
                if (!gotSecond) {
                    continue;
                }

                try {
                    boolean portionTaken = takePortionWithWaiter();
                    if (!portionTaken) {
                        running = false;
                    }
                } finally {
                    returnSpoons(sp);
                }

            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            } catch (Throwable t) {
                System.out.println("[programmer.run] throwable error - " + t.getMessage());
            }
        }
    }

    private void talkAboutTeachers() throws InterruptedException {
        action(ts.getTalkTimeMillisMin(), ts.getTalkTimeMillisMax());
    }

    private void eatRation() throws InterruptedException {
        action(ts.getEatTimeMillisMin(), ts.getEatTimeMillisMax());
    }

    private TwoSpoons checkSpoons() {
        if (leftSpoon.getSpoonIndex() < rightSpoon.getSpoonIndex()) {
            return new TwoSpoons(leftSpoon, rightSpoon);
        } else {
            return new TwoSpoons(rightSpoon, leftSpoon);
        }
    }

    private void action(long minMs, long maxMs) throws InterruptedException {
        long span = Math.max(0, maxMs - minMs);

        long ms;
        if (span == 0) {
            ms = minMs;
        } else {
            ms = minMs + r.nextLong(span);
        }

        if (ms > 0) {
            Thread.sleep(ms);
        }
    }

    private boolean acquireSpoonsOrBackoff(TwoSpoons sp) throws InterruptedException {
        sp.first.use();
        boolean gotSecond;
        try {
            long waitMs = TaskStatic.ProjectConfig.PROGRAMMER_WAIT_TIME;
            gotSecond = sp.second.useTimeouted(waitMs);
            if (!gotSecond) {
                sp.first.put();
                tryLater();
                return false;
            }
            return true;
        } catch (InterruptedException ie) {
            sp.first.put();
            throw ie;
        }
    }

    private boolean takePortionWithWaiter() throws InterruptedException {
        w.takeWaiter();
        try {
            if (!rs.eatRation()) {
                return false;
            }
            eatRation();
            stats.increment();
            return true;
        } finally {
            w.letWaiterGo();
        }
    }

    private void returnSpoons(TwoSpoons sp) {
        sp.second.put();
        sp.first.put();
    }

    public void stop() {
        running = false;
    }

    private void tryLater() throws InterruptedException {
        Thread.sleep(r.nextInt(1, TaskStatic.ProjectConfig.PROGRAMMER_WAIT_TIME + 1));
    }
}

