package com.example.payments;

public class CreditCard implements PaymentMethod {

    @Override 
    public void pay(int amountInCents) {
        System.out.println("charging credit card for ..." + amountInCents);
    }
    
}
