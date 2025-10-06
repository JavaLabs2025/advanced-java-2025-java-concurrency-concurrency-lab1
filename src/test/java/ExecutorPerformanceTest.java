import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.labs.config.ExecutorType;
import org.labs.model.Restaurant;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class ExecutorPerformanceTest {
    @ParameterizedTest
    @EnumSource(ExecutorType.class)
    void testAllExecutorTypes(ExecutorType executorType) throws InterruptedException {
        PrintStream originalOut = System.out;
        try {
            System.setOut(new PrintStream(new ByteArrayOutputStream()));

            Restaurant restaurant = new Restaurant(1000, 50, 5, executorType);

            long startTime = System.nanoTime();
            restaurant.startDinner();
            restaurant.awaitCompletion();
            long endTime = System.nanoTime();

            long durationMs = (endTime - startTime) / 1_000_000;
            int mealsEaten = restaurant.getTotalMealsEaten();
            int mealsDifference = restaurant.getEatenMealDifference();

            System.setOut(originalOut);
            System.out.printf("%s: %d ms, %d meals %d difference %n", executorType, durationMs, mealsEaten, mealsDifference);

            assertTrue(mealsEaten > 0, "Should have eaten some meals");

        } finally {
            System.setOut(originalOut);
        }
    }
}