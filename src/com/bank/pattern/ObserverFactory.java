package com.bank.pattern;

import com.bank.model.Transaction;

/**
 * Concrete Observer implementations.
 * Demonstrates: Observer Pattern implementation, Polymorphism
 */

// SMS Alert Observer
class SmsAlertObserver implements TransactionObserver {
    @Override
    public void onTransaction(Transaction txn) {
        System.out.printf("  📱 SMS ALERT: %s of $%.2f on account %s. Balance: $%.2f%n",
                txn.getType(), txn.getAmount(), txn.getAccountNumber(), txn.getBalanceAfter());
    }
}

// Fraud Detection Observer
class FraudDetectionObserver implements TransactionObserver {
    private static final double SUSPICIOUS_AMOUNT = 10000.0;

    @Override
    public void onTransaction(Transaction txn) {
        if (txn.getAmount() > SUSPICIOUS_AMOUNT) {
            System.out.printf("  🚨 FRAUD ALERT: Large transaction detected! $%.2f on %s%n",
                    txn.getAmount(), txn.getAccountNumber());
        }
    }
}

// Email Receipt Observer
class EmailReceiptObserver implements TransactionObserver {
    @Override
    public void onTransaction(Transaction txn) {
        System.out.printf("  📧 EMAIL: Transaction receipt sent for TXN#%s%n",
                txn.getTransactionId());
    }
}

// Factory method to get pre-configured observers
public class ObserverFactory {
    public static TransactionObserver smsAlert()       { return new SmsAlertObserver(); }
    public static TransactionObserver fraudDetection() { return new FraudDetectionObserver(); }
    public static TransactionObserver emailReceipt()   { return new EmailReceiptObserver(); }
}
