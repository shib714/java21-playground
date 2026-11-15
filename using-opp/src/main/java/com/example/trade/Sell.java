package com.example.trade;

public class Sell implements Trade {
	public final String ticker;
	public final int quantity;

	public Sell(String theTicker, int theQuantity) {
		ticker = theTicker;
		quantity = theQuantity;
	}

	@Override
	public void perform() {
		System.out.println("Performing Sell of ticker %s quantity %d".formatted(ticker, quantity));
	}
}
