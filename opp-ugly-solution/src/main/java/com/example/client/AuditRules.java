package com.example.client;

import com.example.trade.Trade;

public class AuditRules {

    
 /**
  * public static void audit(Trade trade) {
    We now have to audit sells and buys differently.

         depending on the type of trade, we have to call
        AuditBuy or AuditSell. So we need a factory.

        
        * The below code has critical bugs as well as design smells
         * 
         * 1. Incorrect Class Resolution (ClassNotFoundException):
         * trade.getClass().getSimpleName() evaluates to "Buy" or "Sell".
         * String concatenation produces "client.Buy".
         * The actual target class is com.example.client.AuditBuy (or AuditSell).
         * Running this immediately crashes at runtime.
         * 
         * 2. Missing Invocation:
         * The instantiated object is assigned to var auditClass (typed as Object). It
         * is never cast to AuditTrade and .audit(trade) is never called.
         * 
         * 3. Allocation on Every Call:
         * Instantiating a new auditor via reflection on every single trade adds
         * performance overhead and garbage collection pressure.
         * 
         * 4. Smell Propagation:
         * Because AuditTrade accepts Trade, both AuditBuy.java and AuditSell.java must
         * still perform manual instanceof checks and throw RuntimeException("unexpected
         * trade").
         

        try {
             var auditClass = Class.forName("client." +
                     trade.getClass().getSimpleName()).getDeclaredConstructor().newInstance();
         } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException
                 | ClassNotFoundException e) {
             throw new RuntimeException(e);
         }
         This is no longer a tolerable smell

  If Only Fixing the Existing Reflection Code (for Demonstration)

If this is meant to demonstrate the reflection-based factory pattern, here is the corrected version that actually runs:

*/


    public static void audit(Trade trade) {
        try {
            String className = "com.example.client.Audit" + trade.getClass().getSimpleName();
            AuditTrade auditor = (AuditTrade) Class.forName(className)
                    .getDeclaredConstructor()
                    .newInstance();
            auditor.audit(trade);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to audit trade: " + trade.getClass().getName(), e);
        }
    }


    /**
     * A better alternative: Clean OOP Registry (Strategy Pattern Without Reflection)
     * 
     * If you need to keep separate auditor classes for independent testing or
     * extensible strategy registration:
     * 
     * Replace dynamic reflection with a static registry map:
     

    private static final Map<Class<? extends Trade>, AuditTrade> AUDITORS = Map.of(
            Buy.class, new AuditBuy(),
            Sell.class, new AuditSell()
    );

    public static void audit(Trade trade) {
        if (trade == null) {
            throw new IllegalArgumentException("Trade cannot be null");
        }

        AuditTrade auditor = AUDITORS.get(trade.getClass());
        if (auditor == null) {
            throw new IllegalArgumentException(
                    "No auditor registered for trade type: " + trade.getClass().getName());
        }

        auditor.audit(trade);
    }


    Recommended Improvement: Java 21 Pattern Matching switch (Data-Oriented Programming)

Since Trade, Buy, and Sell are external / third-party classes that you cannot modify (as noted in Main.java), the most idiomatic Java 21 approach is pattern matching for switch with guards.

This eliminates reflection, avoids class explosion (AuditBuy, AuditSell, AuditTrade), and keeps business rules cohesive and readable:
     public static void audit(Trade trade) {
        switch (trade) {
            case Buy buy when buy.quantity > 5000 ->
                Notify.message("Buy exceeds limit, needs audit");
            case Sell sell when sell.quantity > 10000 ->
                Notify.message("Sell exceeds limit, needs audit");
            case Buy _, Sell _ -> {} // Valid trades within limits, no audit needed
            case null ->
                throw new IllegalArgumentException("Trade cannot be null");
            default ->
                throw new IllegalArgumentException("Unsupported trade type: " + trade.getClass().getName());
        }
    }  

*/
}
