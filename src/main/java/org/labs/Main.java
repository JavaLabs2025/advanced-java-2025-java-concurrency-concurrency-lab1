package org.labs;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.LongStream;

public class Main {

    private static final Duration talkDuration = Duration.ofNanos(100);
    private static final long programmerCount = 3;
    private static final long foodCount = 10_000;
    private static final long waiterCount = 3;

    public static void main(String[] args) {
        Kitchen kitchen = new Kitchen(foodCount);
        List<Waiter> waiters = LongStream.range(0, waiterCount)
                .mapToObj(num -> new Waiter(kitchen))
                .toList();
        List<Spoon> spoons = LongStream.range(0, programmerCount)
                .mapToObj(num -> new Spoon())
                .toList();
        List<Programmer> programmers = LongStream.range(0, programmerCount)
                .mapToObj(num -> new Programmer(
                        waiters,
                        spoons.get((int) (num % spoons.size())),
                        spoons.get((int) ((num + 1) % spoons.size())),
                        new Random(),
                        talkDuration
                ))
                .toList();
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
        long waiterSum = 0;
        for (var waiter : waiters) {
            System.out.printf("Waiter deliver %d portions\n", waiter.getDeliveredFoodCount());
            waiterSum += waiter.getDeliveredFoodCount();
        }
        System.out.printf("Waiter total deliver %d\n", waiterSum);
        long programmerEat = 0;
        for (var programmer : programmers) {
            System.out.printf("Programmer eat %d portions\n", programmer.getTotalEat());
            programmerEat += programmer.getTotalEat();
        }
        System.out.printf("Programmers total eat %d portions\n", programmerEat);
    }
}