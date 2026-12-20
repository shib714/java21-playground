package com.example.strategy.payment;

public class CreditCardPayment implements PaymentStrategy {



    @Override
    public void pay(double amount) {
        // Implement credit card payment logic here
        System.out.println("Paid $" + amount + " using Credit Card");
    }   

}
