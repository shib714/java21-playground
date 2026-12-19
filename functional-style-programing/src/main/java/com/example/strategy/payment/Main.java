package com.example.strategy.payment;

public class Main {
    public static void main(String[] args) {
        // Create a shopping cart with PayPal payment strategy
        ShoppingCart cart1 = new ShoppingCart(new PayPalPayment("user@example.com", "password"));

        // Create a shopping cart with Credit Card payment strategy
        ShoppingCart cart2 = new ShoppingCart(new CreditCardPayment("1234-5678-9012-3456", "John Doe", "12/25", "123"));

        // Create a shopping cart with UPI payment strategy
        ShoppingCart cart3 = new ShoppingCart(new UPIPayment("user@upi"));

        // Perform checkout
        cart1.checkout(100.0);
        cart2.checkout(200.0);
        cart3.checkout(300.0);


        // Perform checkout using lambda expressions for payment strategies

        PaymentStrategy paypalStrategy = amount -> System.out.println("Paid " + amount + " using PayPal.");
        PaymentStrategy creditCardStrategy = amount -> System.out.println("Paid " + amount + " using Credit Card.");
        PaymentStrategy upiStrategy = amount -> System.out.println("Paid " + amount + "using UPI.");


        paypalStrategy.pay(150.0);
        creditCardStrategy.pay(250.0);  
        upiStrategy.pay(350.0);
        
    }
}   