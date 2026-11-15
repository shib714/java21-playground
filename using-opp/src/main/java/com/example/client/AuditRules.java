package com.example.client;


import java.lang.reflect.InvocationTargetException;

import com.example.trade.Trade;

public class AuditRules {
    
    public static void audit(Trade trade) {
        //We now have to audit sells and buys differently.

        //depending on the type of trade, we have to call
        //AuditBuy or AuditSell. So we need a factory.

        try {
            var auditClass = Class.forName("client." +
                    trade.getClass().getSimpleName()).getDeclaredConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        //This is no longer a tolerable smell
  
    }
}
