package org.labs;

public final class TestCaseSettings {
    final String name;
    final int programmers;
    final int waiters;
    final int rations;
    final int eatMin, eatMax;
    final int talkMin, talkMax;

    TestCaseSettings(
            String name,
            int programmers,
            int waiters,
            int rations,
            int eatMin,
            int eatMax,
            int talkMin,
            int talkMax
    ) {
        this.name = name;
        this.programmers = programmers;
        this.waiters = waiters;
        this.rations = rations;
        this.eatMin = eatMin;
        this.eatMax = eatMax;
        this.talkMin = talkMin;
        this.talkMax = talkMax;
    }

    public TaskStatic toTaskStatic() {
        return new TaskStatic(programmers, waiters, rations, eatMin, eatMax, talkMin, talkMax);
    }

    @Override
    public String toString() {
        return String.format("%s[p=%d,w=%d,r=%d]", name, programmers, waiters, rations);
    }
}