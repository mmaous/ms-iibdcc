package com.ebank.msebank.exceptions;

public class NegativeAmountException extends RuntimeException {
    public NegativeAmountException(String message) { super(message); }
}
