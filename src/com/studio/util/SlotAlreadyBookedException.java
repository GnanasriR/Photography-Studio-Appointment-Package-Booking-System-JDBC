package com.studio.util;

public class SlotAlreadyBookedException extends Exception{
	private String message;
	public SlotAlreadyBookedException(String message) {
		this.message = message;
	}
	@Override
	public String toString() {
		return "SlotAlreadyBookedException :" + message ;
	}
	
}

