package com.example.client;

import com.example.trade.Sell;
import com.example.trade.Trade;



public class AuditSell implements AuditTrade {
    @Override
    public void audit(Trade trade) {
        if(trade instanceof Sell sell) {
            if(sell.quantity > 10000) {
                Notify.message("Sell exceeds limit, needs audit");
            }
        } else {
            throw new RuntimeException("unexpected trade");
        }
    }
    //Smells rarely descipate. Instead they grow.
    //The issue is there is no one smell, there is a mixture of smells
}
