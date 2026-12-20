package com.example.strategy.payment;

public class PayPalPayment implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        // Implement PayPal payment logic here
        System.out.println("Paid $" + amount + " using PayPal");
    }

}
