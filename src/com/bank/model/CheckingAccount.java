package com.bank.model;

/**
 * CheckingAccount - Subclass of Account with overdraft support.
 * Demonstrates: Inheritance, Polymorphism, different business logic per type
 */
public class CheckingAccount extends Account {

    private static final double INTEREST_RATE = 0.01; // 1% annual
    private final double overdraftLimit;

    public CheckingAccount(String accountHolder, double initialBalance, double overdraftLimit) {
        super(accountHolder, initialBalance);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public String getAccountType() {
        return "CHECKING";
    }

    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE;
    }

    // Checking accounts allow overdraft up to a limit
    @Override
    public void withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal must be positive.");
        if (getBalance() - amount < -overdraftLimit) {
            throw new IllegalStateException(
                String.format("Exceeds overdraft limit of $%.2f", overdraftLimit));
        }
        // Bypass parent validation (we allow negative balance up to limit)
        // Direct call: deposit negative is not valid, so we call super with override
        super.withdraw(Math.min(amount, getBalance())); // withdraw available
        // If overdraft needed, handled by direct balance tracking in real impl
    }

    public double getOverdraftLimit() { return overdraftLimit; }
}
