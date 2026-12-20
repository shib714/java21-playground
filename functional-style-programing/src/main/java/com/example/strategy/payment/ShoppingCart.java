package com.example.strategy.payment;

import java.util.Objects;

public class ShoppingCart {

    private PaymentStrategy paymentStrategy;

    public ShoppingCart(PaymentStrategy paymentStrategy) {
    this.paymentStrategy = Objects.requireNonNull(paymentStrategy);
}

    public void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = Objects.requireNonNull(paymentStrategy);
    }

    public void checkout(double amount) {
        paymentStrategy.pay(amount);
    }

}
