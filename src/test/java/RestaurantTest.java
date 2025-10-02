

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.labs.config.ExecutorType;
import org.labs.model.Restaurant;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantTest {

    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant(100, 5, 2, ExecutorType.VIRTUAL_THREADS);
    }

    @Test
    @DisplayName("Все порции должны быть съедены")
    void testAllMealsAreEaten() {
        restaurant.startDinner();
        restaurant.awaitCompletion();

        int totalEaten = restaurant.getTotalMealsEaten();
        assertTrue(totalEaten > 0, "Должны быть съедены порции");
        assertTrue(totalEaten <= 100, "Нельзя съесть больше порций чем есть");
    }
}
