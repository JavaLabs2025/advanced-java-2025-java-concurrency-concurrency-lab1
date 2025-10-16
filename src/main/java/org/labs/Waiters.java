package org.labs;

import java.util.Comparator;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.atomic.LongAdder;

/**
 * Пулл официантов с приоритетной очередью, обслуживаем сначала самого голодного типочка
 */
public class Waiters {
    private final AtomicInteger permits;
    private final PriorityBlockingQueue<QueueNode> queue;
    private final ReentrantLock lock = new ReentrantLock();
    private static final AtomicLong qOrder = new AtomicLong();

    public Waiters(int waitersCount, int programmersCount) {
        this.permits = new AtomicInteger(waitersCount);
        this.queue = new PriorityBlockingQueue<>(programmersCount,
                Comparator.comparingLong((QueueNode a) -> a.hunger).thenComparingLong(a -> a.placeInQ));
    }

    /**
     * Занять оффицианта с приоритетом по "голоду".
     * @param stats счётчик съеденных рационов у программиста (чем голоднее, тем выше приоритет)
     * @throws InterruptedException
     */
    public void takeWaiter(LongAdder stats) throws InterruptedException {
        QueueNode QueueNode = new QueueNode(stats.sum(), qOrder);

        lock.lock();
        try {
            queue.add(QueueNode);
            if (queue.peek() == QueueNode && permits.get() > 0) {
                permits.decrementAndGet();
                queue.poll();
                QueueNode.isReleased = true;
                QueueNode.latch.countDown();
            }
        } finally {
            lock.unlock();
        }

        try {
            QueueNode.latch.await();
        } catch (InterruptedException ie) {
            lock.lock();
            try {
                if (!QueueNode.isReleased) {
                    queue.remove(QueueNode);
                    throw ie;
                }
            } finally {
                lock.unlock();
            }
        }
    }

    /**
     * Освободить оффицианта
     */
    public void letWaiterGo() {
        lock.lock();
        try {
            QueueNode next = queue.poll();
            if (next != null) {
                next.isReleased = true;
                next.latch.countDown();
            } else {
                permits.incrementAndGet();
            }
        } finally {
            lock.unlock();
        }
    }
}
