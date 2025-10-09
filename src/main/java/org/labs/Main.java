package org.labs;

public class Main {
    public static final boolean DEBUG = true;

    public static void main(String[] args) {
        Restaurant restaurant = new Restaurant(100, 2, 1_000_000, false);
        restaurant.start();
        restaurant.join();
        if (DEBUG) {
            System.out.println("Нечестность = " + restaurant.getUnfairness());
        }
    }
}