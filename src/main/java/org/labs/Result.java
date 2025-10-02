package org.labs;

public record Result(
        long[] eatenByProgrammer,
        long totalEaten,
        long rationsLeft
) {
    @Override
    public long[] eatenByProgrammer() {
        return eatenByProgrammer;
    }

    @Override
    public long totalEaten() {
        return totalEaten;
    }

    @Override
    public long rationsLeft() {
        return rationsLeft;
    }
}
