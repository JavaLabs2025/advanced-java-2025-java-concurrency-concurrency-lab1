package org.labs;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Шкаф со всеми рационами
 */
public class RationShelf {
    private final AtomicLong rationLeft;

    public RationShelf(long rationLeft) {
        this.rationLeft = new AtomicLong(rationLeft);
    }

    /**
     * Метод для взятия рациона, если ещё есть остатки
     * @return Исход попытки взятия рациона
     */
    public boolean takeRation() {
        while (true) {
            long curCount = rationLeft.get();
            if (curCount <= 0) {
                return false;
            }
            if (rationLeft.compareAndSet(curCount, curCount - 1)) {
                return true;
            }
        }
    }

    /**
     * Получить число оставшихся рационов
     * @return Число оставшихся рационов
     */
    public AtomicLong getLeftRations() {
        return rationLeft;
    }
}
