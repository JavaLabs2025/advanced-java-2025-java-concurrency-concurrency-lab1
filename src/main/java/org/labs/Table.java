package org.labs;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;

public class Table {
    final private List<Programmer> programmers;

    public Table(BlockingQueue<Waiter> waiters, int programmersCnt, boolean fairLock) {
        programmers = new ArrayList<>(programmersCnt);
        List<Spoon> spoons = new ArrayList<>(programmersCnt);
        for (int i = 0; i < programmersCnt; i++) {
            if (i % 2 == 0) {
                spoons.add(new Spoon(i / 2, fairLock));
            } else {
                spoons.add(new Spoon(programmersCnt - (i / 2), fairLock));
            }
        }
        for (int i = 0; i < programmersCnt; i++) {
            Spoon left = spoons.get(i);
            Spoon right = spoons.get((i + 1) % programmersCnt);
            programmers.add(new Programmer(waiters, left, right));
        }
    }

    public void start() {
        for (Programmer programmer : this.programmers) {
            programmer.start();
        }
    }

    public double getUnfairness() {
        double mean = 0;
        for (Programmer programmer: programmers) {
            mean += ((double) programmer.getAte()) / programmers.size();
        }
        double unfairness = 0;
        for (Programmer programmer: programmers) {
            unfairness += Math.abs(programmer.getAte() - mean) / (programmers.size());
        }
        return unfairness / mean;
    }
}
