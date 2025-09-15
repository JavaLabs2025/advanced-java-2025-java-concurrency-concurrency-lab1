package org.labs;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.logging.Level;
import java.util.logging.Logger;


@DisplayName("Restaurant Performance Tests")
public class RestaurantPerformanceTest {

    @BeforeAll
    public static void disableLogging() {
        Logger rootLogger = Logger.getLogger("");
        rootLogger.setLevel(Level.OFF);
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 4, 8, 16, 32})
    @DisplayName("Тестирование производительности при различном количестве программистов")
    public void testProgrammerCountPerformance(int programmersCnt) {
        int waitersCnt = 2;
        boolean fairLock = true;

        long executionTime = measurePerformance(programmersCnt, waitersCnt, fairLock);

        System.out.printf("Программистов: %d, Официантов: %d, Fair Lock: %s%n", programmersCnt, waitersCnt, fairLock);
        System.out.printf("Время выполнения: %dмс%n", executionTime);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 4, 8})
    @DisplayName("Тестирование производительности при различном количестве официантов")
    public void testWaiterCountPerformance(int waitersCnt) {
        int programmersCnt = 16;
        boolean fairLock = true;

        long executionTime = measurePerformance(programmersCnt, waitersCnt, fairLock);

        System.out.printf("Программистов: %d, Официантов: %d, Fair Lock: %s%n", programmersCnt, waitersCnt, fairLock);
        System.out.printf("Время выполнения: %dms%n", executionTime);
    }

    @ParameterizedTest
    @CsvSource({"4, 2, true", "4, 2, false", "8, 2, true", "8, 2, false", "16, 4, true", "16, 4, false"})
    @DisplayName("Тестирование производительности при различных типах блокировок")
    public void testFairVsUnfairLockPerformance(int programmersCnt, int waitersCnt, boolean fairLock) {
        long executionTime = measurePerformance(programmersCnt, waitersCnt, fairLock);

        System.out.printf("Программистов: %d, Официантов: %d, Fair Lock: %s%n", programmersCnt, waitersCnt, fairLock);
        System.out.printf("Время выполнения: %dмс%n", executionTime);
    }

    @Test
    @DisplayName("Стресс-тест с высокой конкурентостью")
    public void stressTest() {
        int programmersCnt = 64;
        int waitersCnt = 16;
        boolean fairLock = true;

        long executionTime = measurePerformance(programmersCnt, waitersCnt, fairLock);

        System.out.printf("Стресс-тест - Программистов: %d, Официантов: %d%n", programmersCnt, waitersCnt);
        System.out.printf("Время выполнения: %dms%n", executionTime);
    }

    private long measurePerformance(int programmersCnt, int waitersCnt, boolean fairLock) {
        final int warmupIterations = 2;
        final int measurementIterations = 4;

        // Прогрев
        System.out.printf("Прогрев (%d итераций)...%n", warmupIterations);
        for (int i = 0; i < warmupIterations; i++) {
            runSingleIteration(programmersCnt, waitersCnt, fairLock);
        }

        // Измерения для усреднения
        System.out.printf("Измерение производительности (%d итераций)...%n", measurementIterations);
        long totalTime = 0;
        for (int i = 0; i < measurementIterations; i++) {
            long iterationTime = runSingleIteration(programmersCnt, waitersCnt, fairLock);
            totalTime += iterationTime;
            System.out.printf("\tИтерация %d: %dмс%n", i + 1, iterationTime);
        }

        long averageTime = totalTime / measurementIterations;
        System.out.printf("Среднее время: %d мс\n", averageTime);

        return averageTime;
    }

    private long runSingleIteration(int programmersCnt, int waitersCnt, boolean fairLock) {
        long startTime = System.currentTimeMillis();

        Restaurant restaurant = new Restaurant(programmersCnt, waitersCnt, 100_000, fairLock);
        restaurant.start();
        restaurant.join();

        System.out.println("Нечестность = " + restaurant.getUnfairness());
        assert !fairLock || restaurant.getUnfairness() < 0.1;
        long endTime = System.currentTimeMillis();

        return endTime - startTime;
    }

}
