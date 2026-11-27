package com.example.payments;

public class BankTransfer implements PaymentMethod {

    @Override
    public void pay(int amountInCents) {
        System.out.println("bank transfer for the amount... " + amountInCents);
    }
    
}
