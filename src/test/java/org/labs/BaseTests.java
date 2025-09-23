package org.labs;

import org.junit.jupiter.api.RepeatedTest;

import java.time.Duration;

public class BaseTests {

    @RepeatedTest(20)
    public void baseTest() {
        TestTable testTable = new TestTable(1_000, 3, 7, Duration.ZERO);
        testTable.run();
        testTable.testResult();
    }

    @RepeatedTest(20)
    public void nonZeroDurationTest() {
        TestTable testTable = new TestTable(1_000, 3, 7, Duration.ofNanos(100));
        testTable.run();
        testTable.testResult();
    }

    @RepeatedTest(20)
    public void manyProgrammerTest() {
        TestTable testTable = new TestTable(1_000, 2, 100, Duration.ZERO);
        testTable.run();
        testTable.testResult();
    }

    @RepeatedTest(20)
    public void manyWaitersTest() {
        TestTable testTable = new TestTable(1_000, 1000, 2, Duration.ZERO);
        testTable.run();
        testTable.testResult();
    }

}
