package org.labs;

import org.labs.config.AppConfig;
import org.labs.config.ExecutorType;
import org.labs.model.Restaurant;

public class Main {

    public static void main(String[] args) {
        int numProgrammers = AppConfig.getNumProgrammers();
        int numWaiters = AppConfig.getNumWaiters();
        int maxMeals = AppConfig.getMaxMeals();
        ExecutorType executorType = AppConfig.getExecutorType();
        Restaurant restaurant = new Restaurant(maxMeals, numProgrammers, numWaiters, executorType);

        long startTime = System.currentTimeMillis();
        restaurant.startDinner();


        restaurant.awaitCompletion();

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        restaurant.printStatistics();

        System.out.println("\nTotal dinner time: " + duration + " ms");
        System.out.println("Dinner completed successfully!");
    }
}