package com.example.strategy.payment;

public class CreditCardPayment implements PaymentStrategy {

    private String cardNumber;
    private String cardHolderName;
    private String expirationDate;
    private String cvv;

    public CreditCardPayment(String cardNumber, String cardHolderName, String expirationDate, String cvv) {
        this.cardNumber = cardNumber;
        this.cardHolderName = cardHolderName;
        this.expirationDate = expirationDate;
        this.cvv = cvv;
    }

    @Override
    public void pay(double amount) {
        // Implement credit card payment logic here
        System.out.println("Paid " + amount + " using Credit Card.");
    }   

}
