package com.bank.exception;

/**
 * Custom Exception Hierarchy for Bank System.
 * Demonstrates: Custom exceptions, Exception hierarchy, Checked vs Unchecked
 */

// Base custom exception (checked - must be handled)
public class BankException extends Exception {
    private final String errorCode;

    public BankException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() { return errorCode; }

    @Override
    public String toString() {
        return "[" + errorCode + "] " + getMessage();
    }
}
