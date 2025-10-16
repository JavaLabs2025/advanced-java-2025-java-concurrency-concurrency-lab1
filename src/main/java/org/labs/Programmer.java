package org.labs;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.LongAdder;

/**
 * Класс программистов, которые будут конкурентно есть еду
 */
public class Programmer implements Runnable {
    private final Spoon leftSpoon;
    private final Spoon rightSpoon;
    private final RationShelf rs;
    private final Waiters w;
    private final TaskStatic ts;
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
    }

    /**
     * Метод поедания еды программистом, здесь происходит периодическая болтовня, взятие ложек и поедание рационов
     */
    @Override
    public void run() {
        while (running) {
            try {
                talkAboutTeachers();
                w.takeWaiter(stats);
                try {
                    TwoSpoons sp = checkSpoons();
                    if (tryTakeSpoons(sp)) {
                        try {
                            if (!rs.takeRation()) {
                                running = false;
                                continue;
                            }
                            eatRation();
                            stats.increment();
                        } finally {
                            returnSpoons(sp);
                        }
                    }
                } finally {
                    w.letWaiterGo();
                }
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            } catch (Throwable t) {
                System.out.println("[programmer.run] throwable error - " + t.getMessage());
            }
        }
    }

    /**
     * Метод для взятия ложек, проверяем можем ли мы взять обе ложки в каком-то временном интервале.
     * Если нет, то возвращаем обе ложки
     * @param sp Набор ложек, которые мы можем взять
     * @return исход взятия обеих ложек (true если взяли обе
     * @throws InterruptedException
     */
    private boolean tryTakeSpoons(TwoSpoons sp) throws InterruptedException {
        long waitTime = TaskStatic.ProjectConfig.PROGRAMMER_WAIT_TIME;
        if (!sp.first.useWithTimeOut(waitTime)) {
            return false;
        }
        boolean gotSecond;
        try {
            gotSecond = sp.second.useWithTimeOut(waitTime);
            if (!gotSecond) {
                sp.first.put();
                return false;
            }
            return true;
        } catch (InterruptedException ie) {
            sp.first.put();
            throw ie;
        }
    }

    /**
     * Метод для болтовни, программист будет болтать какое-то случайное время, в рамках заданных настроек
     * @throws InterruptedException
     */
    private void talkAboutTeachers() throws InterruptedException {
        action(ts.getTalkTimeMillisMin(), ts.getTalkTimeMillisMax());
    }

    /**
     * То же самое, что и talkAboutTeachers, только для поедания еды (работает с другим временем)
     * @throws InterruptedException
     */
    private void eatRation() throws InterruptedException {
        action(ts.getEatTimeMillisMin(), ts.getEatTimeMillisMax());
    }

    /**
     * Метод проверки, что программист будет брать две ложки, которые лежат рядом с ним
     * @return Объект-хелпер с двумя ложками, которые может взять программист
     */
    private TwoSpoons checkSpoons() {
        if (leftSpoon.getSpoonIndex() < rightSpoon.getSpoonIndex()) {
            return new TwoSpoons(leftSpoon, rightSpoon);
        } else {
            return new TwoSpoons(rightSpoon, leftSpoon);
        }
    }

    /**
     * Метод выполнения каког-то действия - есть или болтать
     * @param minMs Минимальное время выполнения действия
     * @param maxMs Максимальное время выполнения действия
     * @throws InterruptedException
     */
    private void action(long minMs, long maxMs) throws InterruptedException {
        long span = Math.max(0, maxMs - minMs);

        long ms;
        if (span == 0) {
            ms = minMs;
        } else {
            ms = minMs + ThreadLocalRandom.current().nextLong(span);
        }

        if (ms > 0) {
            Thread.sleep(ms);
        }
    }

    /**
     * Возможность позвать свободного оффицианта и взять у него рацион
     * @return Исход возможности взятия рациона
     * @throws InterruptedException
     */
    private boolean takePortionWithWaiter() throws InterruptedException {
        w.takeWaiter(stats);
        try {
            if (!rs.takeRation()) {
                return false;
            }
            eatRation();
            stats.increment();
            return true;
        } finally {
            w.letWaiterGo();
        }
    }

    /**
     * Возврат обеих ложек
     * @param sp Набор ложек конкретного программиста
     */
    private void returnSpoons(TwoSpoons sp) {
        sp.second.put();
        sp.first.put();
    }

    /**
     * Стоп выполнения досуга поедания рациона
     */
    public void stop() {
        running = false;
    }
}

