package com.example.client;

import com.example.orders.OrderProcessor;
import com.example.payments.BankTransfer;
import com.example.payments.CreditCard;



public class Main {
  public static void main(String[] args) {
    
    var orderProcessor = new OrderProcessor();

    orderProcessor.processOrder(new CreditCard(/* ... details ...*/));

    orderProcessor.processOrder(new BankTransfer(/* ... detail ...*/));
  }
}

