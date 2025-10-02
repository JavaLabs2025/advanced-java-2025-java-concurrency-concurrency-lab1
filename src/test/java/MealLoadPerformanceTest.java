import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.labs.config.ExecutorType;
import org.labs.model.Restaurant;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class MealLoadPerformanceTest {
    @ParameterizedTest
    @ValueSource(ints = {100, 1000, 10_000, 20_000})
    void testWithMealAmount(int mealAmount) {
        PrintStream originalOut = System.out;
        try {
            System.setOut(new PrintStream(new ByteArrayOutputStream()));

            int numProgrammers = 100;
            int numWaiters = 10;
            ExecutorType executorType = ExecutorType.FIXED_THREAD_POOL;

            Restaurant restaurant = new Restaurant(mealAmount, numProgrammers, numWaiters, executorType);

            long startTime = System.nanoTime();
            restaurant.startDinner();
            restaurant.awaitCompletion();
            long endTime = System.nanoTime();

            long durationMs = (endTime - startTime) / 1_000_000;
            int mealsEaten = restaurant.getTotalMealsEaten();
            int mealsDifference = restaurant.getEatenMealDifference();
            double mealsPerSecond = (double) mealsEaten / (durationMs / 1000.0);

            System.setOut(originalOut);
            System.out.printf("%s with %d meals: %d difference %d ms (%.2f meals/sec)%n",
                    executorType, mealAmount, mealsDifference, durationMs, mealsPerSecond);

            assertEquals(mealAmount, mealsEaten, "All meals should be eaten");

        } finally {
            System.setOut(originalOut);
        }
    }
}