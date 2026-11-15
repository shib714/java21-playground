package com.example.payments;

import java.util.logging.Logger;

public class CreditCard implements PaymentMethod {

    protected static final Logger log = Logger.getLogger(CreditCard.class.getName());

    @Override
    public void pay(int amountInCents) {
        log.info(() -> "charging credit card for ..." + amountInCents);
    }
}
