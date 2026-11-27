package com.example.trade;

public class Buy  implements Trade {

    @Override
    public void perform() {
        System.out.println("Performing a buy trade...");
    }
    
}
