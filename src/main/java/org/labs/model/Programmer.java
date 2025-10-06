package org.labs.model;

import java.util.Comparator;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

class Programmer implements Runnable {
    private final int id;
    private final Spoon firstSpoon;
    private final Spoon secondSpoon;
    private final Waiter waiter;
    private final AtomicInteger mealsEaten = new AtomicInteger(0);
    private final AtomicBoolean permissionToEat = new AtomicBoolean(false);
    private volatile boolean running = true;

    public Programmer(int id, Spoon leftSpoon, Spoon rightSpoon, Waiter waiter) {
        this.id = id;
        this.waiter = waiter;

        // Определяем порядок взятия ложек для избежания deadlock
        if (leftSpoon.getId() < rightSpoon.getId()) {
            this.firstSpoon = leftSpoon;
            this.secondSpoon = rightSpoon;
        } else {
            this.firstSpoon = rightSpoon;
            this.secondSpoon = leftSpoon;
        }
    }

    @Override
    public void run() {
        try {
            while (running && waiter.isKitchenOpen()) {
                think();
                requestToEat();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            System.out.println("Programmer " + id + " finished. Eaten: " + mealsEaten.get() + " meals");
        }
    }

    private void think() throws InterruptedException {
        System.out.println("Programmer " + id + " is thinking");
        Thread.sleep(ThreadLocalRandom.current().nextInt(100, 200));
    }

    private void requestToEat() throws InterruptedException {
        if (!running || !waiter.isKitchenOpen()) {
            return;
        }

        permissionToEat.set(false);
        waiter.placeOrder(this);

        synchronized (this) {
            if (!permissionToEat.get()) {
                wait(5000); // Долгий таймаут, просто чтобы не блокировать навсегда
            }
        }

        if (permissionToEat.get() && running) {
            eat();
        }
    }

    private void eat() throws InterruptedException {
        System.out.println("Programmer " + id + " has food, waiting for spoons...");

        firstSpoon.acquire();
        try {
            secondSpoon.acquire();

            Thread.sleep(ThreadLocalRandom.current().nextInt(100, 200));
            try {
                System.out.println("Programmer " + id + " is eating (" + (mealsEaten.get() + 1) + " meal)");
                mealsEaten.incrementAndGet();
                System.out.println("Programmer " + id + " finished eating");
            } finally {
                secondSpoon.release();
            }
        } finally {
            firstSpoon.release();
        }
    }

    public void receiveMeal() {
        permissionToEat.set(true);
        synchronized (this) {
            notify();
        }
    }

    public void stop() {
        running = false;
        synchronized (this) {
            notifyAll();
        }
    }

    public static Comparator<Programmer> getMealsEatenComparator() {
        return Comparator.comparingInt(Programmer::getMealsEaten);
    }

    public int getMealsEaten() { return mealsEaten.get(); }
    public void setPermissionToEat(boolean permission) { permissionToEat.set(permission); }
    public int getId() { return id; }
}
