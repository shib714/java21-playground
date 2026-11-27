package com.example.orders;

import com.example.payments.PaymentMethod;

public class OrderProcessor {

        //loose coupling makes code easier to test and to extend
    //DIP: A concrete class should not depend on another concrete class,
    //instead both should depend on an interface or abstraction.

    //With this change, thanks to DIP, the code is extensible - please never say this

    //With this change, thanks to DIP, the code is extensible for
    //accepting payment from any one of the different payment methods
    //that conform to the PaymentMethod interface.

    //OOP is a great tool when we want to make code extensible for
    //reasonable changes in requirements, where such change can be
    //modelled within reason using OOP.
    public void processOrder(PaymentMethod paymentMethod) {
        //... do work
        paymentMethod.pay(1000);
        //... do more work
    }
}
    

