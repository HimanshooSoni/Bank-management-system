package com.bank.exception;

public class InsufficientFundsException extends BankException {
    private final double requested;
    private final double available;

    public InsufficientFundsException(double requested, double available) {
        super("INSUF_FUNDS",
            String.format("Insufficient funds. Requested: $%.2f, Available: $%.2f",
                requested, available));
        this.requested = requested;
        this.available = available;
    }

    public double getRequested() { return requested; }
    public double getAvailable() { return available; }
}
