package com.studio.util;

public class ActiveBookingException extends Exception {
	private String message;
	public ActiveBookingException(String message) {
		this.message = message;
	}
	@Override
	public String toString() {
		return "ActiveBookingException :" + message ;
	}
	
}
