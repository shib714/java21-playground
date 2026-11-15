package com.example.trade;

import java.util.logging.Logger;

public record Buy(String ticker, int quantity) implements Trade {

	protected static final Logger log = Logger.getLogger(Buy.class.getName());
  
	@Override 
	public void perform() {	  

	  log.info("Performing Buy of ticker %s quantity %d".formatted(ticker, quantity));
	}
}
