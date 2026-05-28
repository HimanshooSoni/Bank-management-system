package com.bank.pattern;

import com.bank.model.Transaction;

/**
 * Observer Pattern - for real-time transaction notifications.
 * Demonstrates: Observer Design Pattern, Interface-based callbacks, Loose coupling
 *
 * WHY OBSERVER? When a transaction happens, multiple systems (SMS, Email, Fraud Detection)
 * need to be notified WITHOUT the core bank service knowing about them.
 */

// Observer interface
public interface TransactionObserver {
    void onTransaction(Transaction transaction);
}
