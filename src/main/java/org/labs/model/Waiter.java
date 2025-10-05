package org.labs.model;

import java.util.Collection;
import java.util.PriorityQueue;
import java.util.concurrent.PriorityBlockingQueue;

public class Waiter implements Runnable {
    private final int id;
    private final Kitchen kitchen;
    private final PriorityBlockingQueue<Programmer> programmerQueue;
    private volatile boolean running = true;

    public Waiter(int id, Kitchen kitchen) {
        this.id = id;
        this.kitchen = kitchen;
        this.programmerQueue = new PriorityBlockingQueue<>(10, Programmer.getMealsEatenComparator());
    }

    public void placeOrder(Programmer programmer) {
        if (running && kitchen.hasMeals()) {
            programmerQueue.offer(programmer);
        }
    }

    public boolean isKitchenOpen() {
        return kitchen.hasMeals() && running;
    }

    @Override
    public void run() {
        System.out.println("Waiter " + id + " start working");

        while (running && kitchen.hasMeals()) {
            Programmer programmer = programmerQueue.poll();
            if (programmer == null) {
                continue;
            }

            // Пытаемся получить еду с кухни
            if (kitchen.tryTakeMeal()) {
                System.out.println("Waiter " + id + " serving meal to programmer " + programmer.getId());

                // Сообщаем программисту, что еда готова
                programmer.receiveMeal();
            } else {
                programmerQueue.offer(programmer);
            }

        }

        notifyAllprogrammers();
        System.out.println("Waiter " + id + " finished");
    }

    // после окончания работы очищаем очередь программистов
    private void notifyAllprogrammers() {
        Programmer programmer;
        while ((programmer = programmerQueue.poll()) != null) {
            programmer.setPermissionToEat(false);
            synchronized (programmer) {
                programmer.notify();
            }
        }
    }

    public void stop() {
        running = false;
    }
}
