package com.example.strategy.payment;

public class Main {
    public static void main(String[] args) {
        ShoppingCart cart = new ShoppingCart(new CreditCardPayment());
        cart.checkout(100);
        cart.setPaymentStrategy(new PayPalPayment());
        cart.checkout(200);
        cart.setPaymentStrategy(new UPIPayment());
        cart.checkout(300);

        // Perform checkout using lambda expressions for payment strategies

        PaymentStrategy paypalStrategy = amount -> System.out.println("Paid " + amount + " using PayPal.");
        PaymentStrategy creditCardStrategy = amount -> System.out.println("Paid " + amount + " using Credit Card.");
        PaymentStrategy upiStrategy = amount -> System.out.println("Paid " + amount + "using UPI.");

        paypalStrategy.pay(150.0);
        creditCardStrategy.pay(250.0);
        upiStrategy.pay(350.0);

    }
}