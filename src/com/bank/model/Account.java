package com.bank.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Abstract base class for all account types.
 * Demonstrates: Abstraction, Encapsulation, OOP principles
 */
public abstract class Account {

    // Encapsulation - private fields with controlled access
    private final String accountId;
    private final String accountHolder;
    private double balance;
    private final String accountNumber;
    private final LocalDateTime createdAt;
    private boolean active;

    // Constructor
    public Account(String accountHolder, double initialBalance) {
        this.accountId     = UUID.randomUUID().toString();
        this.accountHolder = accountHolder;
        this.balance       = initialBalance;
        this.accountNumber = generateAccountNumber();
        this.createdAt     = LocalDateTime.now();
        this.active        = true;
    }

    // Abstract method - must be implemented by subclasses (Polymorphism)
    public abstract String getAccountType();
    public abstract double calculateInterest();

    // Common behavior
    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive.");
        this.balance += amount;
    }

    public void withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal amount must be positive.");
        if (amount > this.balance) throw new IllegalStateException("Insufficient balance.");
        this.balance -= amount;
    }

    private String generateAccountNumber() {
        return "ACC" + System.currentTimeMillis() % 1000000;
    }

    // Getters (no setters for immutable fields - encapsulation)
    public String getAccountId()     { return accountId; }
    public String getAccountHolder() { return accountHolder; }
    public double getBalance()       { return balance; }
    public String getAccountNumber() { return accountNumber; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isActive()        { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return String.format("[%s] %s | Holder: %s | Balance: $%.2f | Active: %s",
                getAccountType(), accountNumber, accountHolder, balance, active);
    }
}
