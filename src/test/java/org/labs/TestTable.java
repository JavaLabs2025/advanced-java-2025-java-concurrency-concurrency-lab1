package org.labs;

import org.junit.jupiter.api.Assertions;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.LongStream;

public class TestTable {

    private final long foodCount;

    private final List<Waiter> waiters;
    private final List<Spoon> spoons;
    private final List<Programmer> programmers;

    public TestTable(long foodCount, long waiterCount, long programmerCount, Duration talkDuration) {
        this.foodCount = foodCount;
        Kitchen kitchen = new Kitchen(foodCount);
        waiters = LongStream.range(0, waiterCount)
                .mapToObj(num -> new Waiter(kitchen))
                .toList();
        spoons = LongStream.range(0, programmerCount)
                .mapToObj(num -> new Spoon())
                .toList();
        programmers = LongStream.range(0, programmerCount)
                .mapToObj(num -> new Programmer(
                        waiters,
                        spoons.get((int) (num % spoons.size())),
                        spoons.get((int) ((num + 1) % spoons.size())),
                        new Random(),
                        talkDuration
                ))
                .toList();
    }

    public void run() {
        List<Thread> threads = new ArrayList<>();
        for (Programmer prog : programmers) {
            Thread t = new Thread(prog);
            threads.add(t);
            t.start();
        }
        threads.forEach((t) -> {
            try {
                t.join();
            } catch (InterruptedException e) {
                throw new RuntimeException("Main thread interrupted");
            }
        });
    }

    public void testResult() {
        Assertions.assertEquals(
                foodCount,
                programmers.stream().mapToLong(Programmer::getTotalEat).sum(),
                "Programmers eat wrong count"
        );
        Assertions.assertEquals(
                foodCount,
                waiters.stream().mapToLong(Waiter::getDeliveredFoodCount).sum(),
                "Waiters deliver wrong count of food"
        );
    }

}
