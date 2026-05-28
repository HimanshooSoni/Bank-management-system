package com.bank.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Immutable Transaction record.
 * Demonstrates: Enum usage, Immutable objects, toString formatting
 */
public class Transaction {

    // Enum for transaction types
    public enum Type {
        DEPOSIT, WITHDRAWAL, TRANSFER, INTEREST
    }

    // Enum for transaction status
    public enum Status {
        SUCCESS, FAILED, PENDING
    }

    private final String transactionId;
    private final String accountNumber;
    private final Type type;
    private final double amount;
    private final double balanceAfter;
    private final LocalDateTime timestamp;
    private final String description;
    private final Status status;

    // Constructor - all final fields set at creation (immutable)
    public Transaction(String accountNumber, Type type, double amount,
                       double balanceAfter, String description, Status status) {
        this.transactionId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.accountNumber = accountNumber;
        this.type          = type;
        this.amount        = amount;
        this.balanceAfter  = balanceAfter;
        this.timestamp     = LocalDateTime.now();
        this.description   = description;
        this.status        = status;
    }

    // Getters only - no setters (immutable)
    public String getTransactionId() { return transactionId; }
    public String getAccountNumber() { return accountNumber; }
    public Type getType()            { return type; }
    public double getAmount()        { return amount; }
    public double getBalanceAfter()  { return balanceAfter; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDescription()   { return description; }
    public Status getStatus()        { return status; }

    @Override
    public String toString() {
        return String.format("TXN#%s | %-12s | %-10s | $%9.2f | Bal: $%9.2f | %s | %s",
                transactionId, type, status, amount, balanceAfter,
                timestamp.toLocalDate(), description);
    }
}
