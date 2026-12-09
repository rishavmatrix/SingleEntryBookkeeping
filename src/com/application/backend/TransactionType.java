package com.application.backend;

public enum TransactionType {
	  DEBIT(1),
	  CREDIT(2);
	 
	 private  int value;

	    private TransactionType(int value) {
	        this.value = value;
	    }

	    public int getValue() {
	        return value;
	    }


}

