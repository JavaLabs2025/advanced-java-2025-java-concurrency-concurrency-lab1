package org.labs;

/**
 * Небольшой хелпер, где лежат ложки, которые может взять или уже взял какой-то программист
 */
public class TwoSpoons {
    final Spoon first;
    final Spoon second;

    TwoSpoons(Spoon first, Spoon second) {
        this.first = first;
        this.second = second;
    }
}