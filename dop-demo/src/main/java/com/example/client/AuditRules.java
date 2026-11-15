package com.example.client;

import java.util.Optional;

import com.example.trade.Buy;
import com.example.trade.Sell;
import com.example.trade.Trade;

public class AuditRules {

    public static void audit(Trade trade) {
        Optional<String> message = switch(trade) {
          case Buy buy when buy.quantity() > 5000 ->
            Optional.of("Buy exceeds limit, needs auditing...");

          case Sell sell when sell.quantity() > 10000 ->
             Optional.of("Sell exceeds limit, needs auditing...");

          case Sell sell when sell.quantity() <= 10000 -> Optional.empty();
          case Buy buy when buy.quantity() <= 5000 -> Optional.empty();
          default -> throw new IllegalStateException("Unexpected value: " + trade);
          
        };

        message.ifPresent(Notify::message);
    }
    //This is the best and the worst there is.

    //This is a lot simpler, less code, easy to discuss with the business,
    //easy to reason about.
    //If we have a new type of trade, the compiler will give us an error
    //that we are not handling.

    //But, when a new trade is introduced, we have to make change to
    //this piece of code. In concept, this code violates Open Closed
    //Principle, Single Responsibility Principle,...

    //But, it is a trade-off we have to evaluate.

    //Questions?
    //How often will we get a new trade?
    //How often do we have to change this code?
    //What is the time, effort, cost to make that change?

    //It really comes down to economics of software development.
    //Cost and effort is not always the same.
}
