package org.labs.model;

import org.labs.config.ExecutorType;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Restaurant {
    private final Kitchen kitchen;
    private final Spoon[] spoons;
    private final Programmer[] programmers;
    private final Waiter[] waiters;
    private final ExecutorService executor;

    public Restaurant(int totalMeals, int numProgrammers, int numWaiters, ExecutorType executorType) {
        // Создаем кухню
        this.kitchen = new Kitchen(totalMeals);

        // Создаем ложки
        this.spoons = new Spoon[numProgrammers];
        for (int i = 0; i < numProgrammers; i++) {
            spoons[i] = new Spoon(i);
        }

        // Создаем официантов
        this.waiters = new Waiter[numWaiters];
        for (int i = 0; i < numWaiters; i++) {
            waiters[i] = new Waiter(i, kitchen);
        }

        // Создаем программистов и распределяем по официантам
        this.programmers = new Programmer[numProgrammers];
        for (int i = 0; i < numProgrammers; i++) {
            Spoon leftSpoon = spoons[i];
            Spoon rightSpoon = spoons[(i + 1) % numProgrammers];
            Waiter assignedWaiter = waiters[i % numWaiters];
            programmers[i] = new Programmer(i, leftSpoon, rightSpoon, assignedWaiter);
        }

        // Создаем executor по переданному типу
        this.executor = createExecutor(executorType, numProgrammers, numWaiters);
    }

    // Ресторан работает так, что программисты перед поеданием супа просят официанта принести еду
    // Официант работает как очередь заказов, а кухня предоставляет доступ к еде для официантов
    public void startDinner() {
        for (Waiter waiter : waiters) {
            executor.execute(waiter);
        }
        for (Programmer programmer : programmers) {
            executor.execute(programmer);
        }
    }

    public void awaitCompletion() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.MINUTES)) {
                System.err.println("Dinner timed out! Forcing shutdown...");
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            kitchen.close();
        }
    }

    public void stopDinner() {
        kitchen.close();
        for (Programmer programmer : programmers) {
            programmer.stop();
        }
        for (Waiter waiter : waiters) {
            waiter.stop();
        }
        executor.shutdownNow();
    }

    public void printStatistics() {
        int totalEaten = 0;
        int minEaten = Integer.MAX_VALUE;
        int maxEaten = Integer.MIN_VALUE;

        for (Programmer programmer : programmers) {
            int eaten = programmer.getMealsEaten();
            totalEaten += eaten;
            minEaten = Math.min(minEaten, eaten);
            maxEaten = Math.max(maxEaten, eaten);
        }

        double averageEaten = (double) totalEaten / programmers.length;

        System.out.printf("Remaining meals: %d%n", kitchen.getRemainingMeals());
        System.out.printf("Total meals eaten: %d%n", totalEaten);
        System.out.printf("Programmers: %d%n", programmers.length);
        System.out.printf("Average per programmer: %.2f meals%n", averageEaten);
        System.out.printf("Range: %d - %d meals%n", minEaten, maxEaten);
        System.out.printf("Difference: %d meals%n", maxEaten - minEaten);
    }

    public int getTotalMealsEaten() {
        int totalEaten = 0;

        for (Programmer programmer : programmers) {
            int eaten = programmer.getMealsEaten();
            totalEaten += eaten;
        }
        return totalEaten;
    }

    public int getEatenMealDifference() {
        if (programmers == null || programmers.length == 0) {
            return 0;
        }

        int minMeals = Integer.MAX_VALUE;
        int maxMeals = Integer.MIN_VALUE;

        for (Programmer programmer : programmers) {
            int mealsEaten = programmer.getMealsEaten();
            minMeals = Math.min(minMeals, mealsEaten);
            maxMeals = Math.max(maxMeals, mealsEaten);
        }

        return maxMeals - minMeals;
    }

    private ExecutorService createExecutor(ExecutorType type, int numProgrammers, int numWaiters) {
        switch (type) {
            case VIRTUAL_THREADS:
                System.out.println("Using Virtual Threads");
                return Executors.newVirtualThreadPerTaskExecutor();

            case FIXED_THREAD_POOL:
                int poolSize = numProgrammers + numWaiters;
                System.out.println("Using Fixed Thread Pool: " + poolSize + " threads");
                return Executors.newFixedThreadPool(poolSize);

            case CACHED_THREAD_POOL:
                System.out.println("Using Cached Thread Pool");
                return Executors.newCachedThreadPool();

            case WORK_STEALING_POOL:
                int parallelism = Math.max(1, Runtime.getRuntime().availableProcessors());
                System.out.println("Using Work Stealing Pool: " + parallelism + " parallelism");
                return Executors.newWorkStealingPool(parallelism);

            default:
                throw new IllegalArgumentException("Unknown executor type: " + type);
        }
    }
}
