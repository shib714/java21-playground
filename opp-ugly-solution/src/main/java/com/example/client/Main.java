package com.example.client;

import com.example.trade.Buy;
import com.example.trade.Sell;
import com.example.trade.Trade;

public class Main {

  public static void main(String[] args) {
    // Trade, Buy, Sell are third party class
    processTrade(new Buy("GOOG", 200));
    processTrade(new Buy("AMZN", 60000));

    processTrade(new Sell("MSFT", 300));
    processTrade(new Sell("INTC", 30000));
  }

  private static void processTrade(Trade trade) {
    // suppose your business says we need to conform to
    // a legal requirement.
    // If buys are for quantity > 5000 or sells are for
    // quantity > 10000 we need to audit

    AuditRules.audit(trade);
    trade.perform();
  }
}
