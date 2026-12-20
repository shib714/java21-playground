package com.example.strategy.payment;

public class UPIPayment implements PaymentStrategy {

 

    @Override
    public void pay(double amount) {
        // Implement UPI payment logic here
        System.out.println("Paid $" + amount + " using UPI");
    }

}
