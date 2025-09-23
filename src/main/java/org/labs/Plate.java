package org.labs;

import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Plate {

    private static final Logger logger = Logger.getLogger("Plate");

    private final AtomicReference<FoodStatus> foodStatus = new AtomicReference<>(FoodStatus.NO_FOOD);

    public enum FoodStatus {
        NO_FOOD,
        AWAIT_FOOD,
        HAVE_FOOD,
        NO_MORE_FOOD
    }

    public FoodStatus getStatus() {
        return foodStatus.get();
    }

    public void startAwaitFood() {
        var exchangeResult = foodStatus.compareAndExchange(FoodStatus.NO_FOOD, FoodStatus.AWAIT_FOOD);
        if (exchangeResult != FoodStatus.NO_FOOD) {
            logger.log(Level.WARNING, "Start await food in not expected status " + exchangeResult);
        }
    }

    public void receiveFood() {
        var exchangeResult = foodStatus.compareAndExchange(FoodStatus.AWAIT_FOOD, FoodStatus.HAVE_FOOD);
        if (exchangeResult != FoodStatus.AWAIT_FOOD) {
            logger.log(Level.WARNING, "Receive food in not expected status " + exchangeResult);
        }
    }

    public void noMoreFood() {
        var exchangeResult = foodStatus.compareAndExchange(FoodStatus.AWAIT_FOOD, FoodStatus.NO_MORE_FOOD);
        if (exchangeResult != FoodStatus.AWAIT_FOOD) {
            logger.log(Level.WARNING, "Mark status no more food in not expected status " + exchangeResult);
        }
    }

    public boolean consumeFood() {
        var exchangeResult = foodStatus.compareAndExchange(FoodStatus.HAVE_FOOD, FoodStatus.NO_FOOD);
        return exchangeResult == FoodStatus.HAVE_FOOD;
    }

}
