package com.bank.pattern;

/**
 * BankConfig - Singleton Pattern (Thread-Safe using Bill Pugh / Initialization-on-demand)
 * Demonstrates: Singleton Design Pattern, Thread Safety, Lazy initialization
 *
 * WHY SINGLETON? Only ONE configuration should exist for the entire bank system.
 */
public class BankConfig {

    private final String bankName;
    private final String bankCode;
    private final double transactionFeePercent;
    private final int maxDailyTransactions;

    // Private constructor - prevents direct instantiation
    private BankConfig() {
        this.bankName               = "JavaCore National Bank";
        this.bankCode               = "JCB001";
        this.transactionFeePercent  = 0.001; // 0.1%
        this.maxDailyTransactions   = 10;
    }

    // Bill Pugh Singleton - thread-safe without synchronized overhead
    private static class SingletonHolder {
        private static final BankConfig INSTANCE = new BankConfig();
    }

    public static BankConfig getInstance() {
        return SingletonHolder.INSTANCE;
    }

    public String getBankName()             { return bankName; }
    public String getBankCode()             { return bankCode; }
    public double getTransactionFeePercent(){ return transactionFeePercent; }
    public int getMaxDailyTransactions()    { return maxDailyTransactions; }

    @Override
    public String toString() {
        return String.format("Bank: %s (%s) | Fee: %.1f%% | Max Txn/day: %d",
                bankName, bankCode, transactionFeePercent * 100, maxDailyTransactions);
    }
}
