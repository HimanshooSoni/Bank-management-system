package com.bank.model;

/**
 * SavingsAccount - Subclass of Account.
 * Demonstrates: Inheritance, Method Overriding, Polymorphism
 */
public class SavingsAccount extends Account {

    private static final double INTEREST_RATE = 0.04; // 4% annual
    private static final double MIN_BALANCE   = 500.0;

    public SavingsAccount(String accountHolder, double initialBalance) {
        super(accountHolder, initialBalance);
        if (initialBalance < MIN_BALANCE) {
            throw new IllegalArgumentException(
                "Savings account requires minimum balance of $" + MIN_BALANCE);
        }
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }

    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE;
    }

    // Override withdraw to enforce minimum balance
    @Override
    public void withdraw(double amount) {
        if (getBalance() - amount < MIN_BALANCE) {
            throw new IllegalStateException(
                "Cannot withdraw: balance would fall below minimum $" + MIN_BALANCE);
        }
        super.withdraw(amount);
    }

    public void applyInterest() {
        double interest = calculateInterest();
        deposit(interest);
        System.out.printf("  Interest applied: $%.2f to account %s%n",
                interest, getAccountNumber());
    }

    public static double getMinBalance() { return MIN_BALANCE; }
    public static double getInterestRate() { return INTEREST_RATE; }
}
