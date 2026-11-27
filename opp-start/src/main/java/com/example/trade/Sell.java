package com.example.trade;

public class Sell  implements Trade {

    @Override
    public void perform() {
        System.out.println("Performing a sell trade...");
    }
    
}
