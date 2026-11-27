package com.example.trade;

public class Buy implements Trade {

	public final String ticker;
	public final int quantity;

	public Buy(String theTicker, int theQuantity) {
		ticker = theTicker;
		quantity = theQuantity;
	}

	@Override
	public void perform() {
		System.out.println("Performing Buy of ticker %s quantity %d".formatted(ticker, quantity));
	}
}
