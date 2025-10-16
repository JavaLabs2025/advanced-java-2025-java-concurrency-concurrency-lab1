package org.labs;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.*;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Tag("dinner")
class DinnerSimulationTest {

    static Stream<TestCaseSettings> testCases() {
        return Stream.of(
            new TestCaseSettings("1-1-20", 1, 1, 20, 1, 3, 1, 3),
            new TestCaseSettings("5-2-200", 5, 2, 200, 1, 3, 1, 3),
            new TestCaseSettings("7-2-300", 7, 2, 300, 2, 5, 2, 5),
            new TestCaseSettings("8-5-300", 8, 5, 300, 1, 2, 1, 2),
            new TestCaseSettings("10-1-400", 10, 1, 400, 1, 2, 1, 2),
            new TestCaseSettings("30-1-3000", 30, 1, 1000, 1, 2, 1, 2),
            new TestCaseSettings("7-2-10000", 7, 2, 10000, 1, 2, 1, 2)
        );
    }

    @Order(1)
    @DisplayName("Test ends in time without deadlocks")
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("testCases")
    void finishesWithinTimeout(TestCaseSettings sc) {
        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> {
            Result r = Main.startDinner(sc.toTaskStatic());
            assertNotNull(r);
        });
    }

    @Order(2)
    @DisplayName("Ration counts correctly, no over/underusage")
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("testCases")
    void allRationsEaten(TestCaseSettings sc) throws InterruptedException {
        Result r = Main.startDinner(sc.toTaskStatic());
        long sumEaten = Arrays.stream(r.eatenByProgrammer()).sum();
        long left = r.rationsLeft();

        assertEquals(0L, left, "Should be zero rations left");
        assertEquals(sc.rations, sumEaten, "Eaten sum must equal total rations");
    }

    @Order(3)
    @DisplayName("Everyone eats almost the same amount of rations (contention-aware)")
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("testCases")
    void fairOrNot(TestCaseSettings sc) throws InterruptedException {
        Result r = Main.startDinner(sc.toTaskStatic());
        long[] arr = r.eatenByProgrammer().clone();
        Arrays.sort(arr);
        long min = arr[0];
        long max = arr[arr.length - 1];

        double allowedDelta = Math.sqrt(sc.rations / (double) sc.programmers);

        assertTrue((max - min) <= allowedDelta,
                String.format("Wide dispersion: min=%d, max=%d, mean≈%.2f, allowed≤%.2f",
                        min, max, sc.rations / (double) sc.programmers, allowedDelta));

//      assertTrue(false,
//              String.format("Wide dispersion: min=%d, max=%d, mean≈%.2f, allowed≤%.2f",
//                      min, max, sc.rations / (double) sc.programmers, allowedDelta));
    }
}
