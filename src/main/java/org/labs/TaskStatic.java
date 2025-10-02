package org.labs;

public class TaskStatic {
    private final int programmersCount;
    private final int waitersCount;
    private final int rationsCount;
    private final long eatTimeMillisMin;
    private final long eatTimeMillisMax;
    private final long talkTimeMillisMin;
    private final long talkTimeMillisMax;

    public TaskStatic(
            int programmersCount,
            int waitersCount,
            int rationsCount,
            long eatTimeMillisMin,
            long eatTimeMillisMax,
            long talkTimeMillisMin,
            long talkTimeMillisMax
    ) {
        this.programmersCount = programmersCount;
        this.waitersCount = waitersCount;
        this.rationsCount = rationsCount;
        this.eatTimeMillisMin = eatTimeMillisMin;
        this.eatTimeMillisMax = eatTimeMillisMax;
        this.talkTimeMillisMin = talkTimeMillisMin;
        this.talkTimeMillisMax = talkTimeMillisMax;
    }

    public int getProgrammersCount() {
        return programmersCount;
    }

    public int getWaitersCount() {
        return waitersCount;
    }

    public int getRationsCount() {
        return rationsCount;
    }

    public long getEatTimeMillisMin() {
        return eatTimeMillisMin;
    }

    public long getEatTimeMillisMax() {
        return eatTimeMillisMax;
    }

    public long getTalkTimeMillisMin() {
        return talkTimeMillisMin;
    }

    public long getTalkTimeMillisMax() {
        return talkTimeMillisMax;
    }

    public static class ProjectConfig {
        public static final int PROGRAMMER_WAIT_TIME = 5;
        public static final int WAIT_UNTIL_RATION_SHELF_IS_EMPTY = 30;
    }
}
