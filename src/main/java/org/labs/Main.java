package org.labs;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;
import java.util.Arrays;

public class Main {
    public record Result(long[] eatenByProgrammer, long totalEaten, long rationsLeft) { }

    public static void main(String[] args) throws InterruptedException {
        TaskStatic ts = new TaskStatic( //
                1,   // programmersCount
                1,    // waitersCount
                20,  // rationsCount
                1,   // eatTimeMillisMin
                3,   // eatTimeMillisMax
                1,   // talkTimeMillisMin
                3    // talkTimeMillisMax
        );

        Result r = startDinner(ts);

        Map<Integer, Long> rationEatenStats = new LinkedHashMap<>();
        for (int i = 0; i < r.eatenByProgrammer.length; i++) {
            rationEatenStats.put(i, r.eatenByProgrammer[i]);
        }

        System.out.println("Rations eaten by each programmer - " + rationEatenStats);
        System.out.println("Rations eaten totally - " + r.totalEaten);
        System.out.println("Rations left - " + r.rationsLeft);
    }

    public static Result startDinner(TaskStatic ts) throws InterruptedException {
        RationShelf rs = new RationShelf(ts.getRationsCount());
        Waiters w = new Waiters(ts.getWaitersCount());

        int n = ts.getProgrammersCount();

        LongAdder[] la = new LongAdder[n];
        Arrays.setAll(la, _ -> new LongAdder());

        Spoon[] s = new Spoon[n];
        for (int i = 0; i < n; i++) {
            s[i] = new Spoon(i);
        }

        ExecutorService programmersExec = Executors.newFixedThreadPool(n);
        List<Programmer> programmersList = new ArrayList<>(n);

        try {
            for (int i = 0; i < n; i++) {
                Spoon l = s[i];
                Spoon r = s[(i + 1) % n];
                Programmer p = new Programmer(l, r, rs, w, ts, la[i]);
                programmersList.add(p);
                programmersExec.submit(p);
            }

            while (rs.getRationleft().get() > 0) {
                Thread.sleep(TaskStatic.ProjectConfig.WAIT_UNTIL_RATION_SHELF_IS_EMPTY);
            }
        } finally {
            for (Programmer p : programmersList) {
                p.stop();
            }
            programmersExec.shutdownNow();
            programmersExec.awaitTermination(3, TimeUnit.SECONDS);
        }

        long[] eaten = new long[n];
        long total = 0;
        for (int i = 0; i < n; i++) {
            eaten[i] = la[i].sum();
            total += eaten[i];
        }
        long left = rs.getRationleft().get();

        return new Result(eaten, total, left);
    }

}