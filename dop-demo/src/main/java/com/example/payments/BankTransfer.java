package com.example.payments;

import java.util.logging.Logger;

public class BankTransfer implements PaymentMethod {

    protected static final Logger log = Logger.getLogger(BankTransfer.class.getName());
    
    @Override
    public void pay(int amountInCents) {
        log.info(() -> "bank transfer for the amount..." + amountInCents);
    }
}
