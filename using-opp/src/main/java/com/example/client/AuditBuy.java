package com.example.client;

import com.example.trade.Buy;
import com.example.trade.Trade;



public class AuditBuy implements AuditTrade {
    
    @Override
    public void audit(Trade trade) {
        if(trade instanceof Buy buy) {
            if(buy.quantity > 5000) {
                Notify.message("Buy exceeds limit, needs audit");
            }
        } else {
            throw new RuntimeException("unexpected trade");
        }
    }
    //How does this feel?
    //Not a clean code
    //Depends on the sense of the person

    //Kent Beck: Code smell
    //I love that metaphor.

    //Code smell is like body odor, we often sense those of others
    //and rarely our own.
}
