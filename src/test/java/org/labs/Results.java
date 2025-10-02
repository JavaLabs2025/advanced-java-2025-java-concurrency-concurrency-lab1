package org.labs;

public final class Results {
    final long[] eatenByProgrammer;
    final long rationsLeft;
    final long totalEaten;

    Results(long[] eatenByProgrammer, long rationsLeft, long totalEaten) {
        this.eatenByProgrammer = eatenByProgrammer;
        this.rationsLeft = rationsLeft;
        this.totalEaten = totalEaten;
    }
}