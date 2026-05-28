package com.bank.service;

import com.bank.exception.AccountNotFoundException;
import com.bank.exception.BankException;
import com.bank.exception.InsufficientFundsException;
import com.bank.model.*;
import com.bank.pattern.BankConfig;
import com.bank.pattern.TransactionObserver;
import com.bank.util.AccountRepository;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Core Bank Service - orchestrates all banking operations.
 *
 * Demonstrates:
 * - Thread safety with synchronized methods
 * - Observer pattern integration
 * - Java Streams & Lambda
 * - Exception handling
 * - Generics usage
 * - Collections (ArrayList, HashMap, LinkedList for transaction history)
 */
public class BankService {

    private final AccountRepository accountRepo;
    private final Map<String, LinkedList<Transaction>> transactionHistory; // account -> txn list

    // Thread-safe observer list (CopyOnWriteArrayList for concurrent access)
    private final List<TransactionObserver> observers = new CopyOnWriteArrayList<>();

    public BankService() {
        this.accountRepo        = new AccountRepository();
        this.transactionHistory = new HashMap<>();
    }

    // ─── Observer Registration ─────────────────────────────────────────────────

    public void registerObserver(TransactionObserver observer) {
        observers.add(observer);
    }

    private void notifyObservers(Transaction txn) {
        // Lambda + forEach (Functional style)
        observers.forEach(observer -> observer.onTransaction(txn));
    }

    // ─── Account Management ────────────────────────────────────────────────────

    public Account createAccount(Account account) {
        accountRepo.save(account);
        transactionHistory.put(account.getAccountNumber(), new LinkedList<>());
        System.out.println("✅ Account created: " + account);
        return account;
    }

    public Account getAccount(String accountNumber) throws AccountNotFoundException {
        return accountRepo.findById(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    // ─── Core Banking Operations ───────────────────────────────────────────────

    // synchronized - only one thread can deposit at a time (thread safety)
    public synchronized Transaction deposit(String accountNumber, double amount)
            throws AccountNotFoundException {

        Account account = getAccount(accountNumber);
        account.deposit(amount);

        Transaction txn = new Transaction(
                accountNumber, Transaction.Type.DEPOSIT, amount,
                account.getBalance(), "Cash deposit", Transaction.Status.SUCCESS);

        recordTransaction(accountNumber, txn);
        notifyObservers(txn);
        return txn;
    }

    public synchronized Transaction withdraw(String accountNumber, double amount)
            throws BankException {

        Account account = getAccount(accountNumber);

        if (account.getBalance() < amount) {
            Transaction failedTxn = new Transaction(
                    accountNumber, Transaction.Type.WITHDRAWAL, amount,
                    account.getBalance(), "Withdrawal failed", Transaction.Status.FAILED);
            recordTransaction(accountNumber, failedTxn);
            throw new InsufficientFundsException(amount, account.getBalance());
        }

        account.withdraw(amount);

        Transaction txn = new Transaction(
                accountNumber, Transaction.Type.WITHDRAWAL, amount,
                account.getBalance(), "Cash withdrawal", Transaction.Status.SUCCESS);

        recordTransaction(accountNumber, txn);
        notifyObservers(txn);
        return txn;
    }

    public synchronized void transfer(String fromAccNo, String toAccNo, double amount)
            throws BankException {

        System.out.printf("%n🔄 Initiating transfer: $%.2f from %s → %s%n",
                amount, fromAccNo, toAccNo);

        withdraw(fromAccNo, amount);

        Transaction toTxn = new Transaction(
                toAccNo, Transaction.Type.TRANSFER, amount,
                getAccount(toAccNo).getBalance() + amount,
                "Transfer received from " + fromAccNo, Transaction.Status.SUCCESS);

        getAccount(toAccNo).deposit(amount);
        recordTransaction(toAccNo, toTxn);
        notifyObservers(toTxn);

        System.out.println("  ✅ Transfer complete.");
    }

    private void recordTransaction(String accountNumber, Transaction txn) {
        transactionHistory.computeIfAbsent(accountNumber, k -> new LinkedList<>()).addFirst(txn);
    }

    // ─── Reporting & Queries (Streams + Lambda) ────────────────────────────────

    public List<Transaction> getTransactionHistory(String accountNumber)
            throws AccountNotFoundException {
        getAccount(accountNumber); // validate account exists
        return Collections.unmodifiableList(
                transactionHistory.getOrDefault(accountNumber, new LinkedList<>()));
    }

    public void printStatement(String accountNumber) throws AccountNotFoundException {
        Account account = getAccount(accountNumber);
        List<Transaction> txns = getTransactionHistory(accountNumber);

        System.out.println("\n" + "═".repeat(85));
        System.out.printf("  ACCOUNT STATEMENT: %s | %s%n",
                account.getAccountNumber(), account.getAccountHolder());
        System.out.println("═".repeat(85));
        System.out.printf("  %-12s | %-12s | %-10s | %-10s | %-10s | %s%n",
                "TXN ID", "TYPE", "STATUS", "AMOUNT", "BALANCE", "DESCRIPTION");
        System.out.println("─".repeat(85));

        if (txns.isEmpty()) {
            System.out.println("  No transactions found.");
        } else {
            txns.forEach(System.out::println); // Method reference
        }

        System.out.printf("%n  Current Balance: $%.2f%n", account.getBalance());
        System.out.println("═".repeat(85) + "\n");
    }

    // Stream-based analytics
    public void printBankSummary() {
        List<Account> allAccounts = accountRepo.findAll();

        System.out.println("\n" + "═".repeat(60));
        System.out.println("  " + BankConfig.getInstance().getBankName() + " - SUMMARY");
        System.out.println("═".repeat(60));

        // Streams: groupingBy, counting, summingDouble
        Map<String, Long> countByType = allAccounts.stream()
                .collect(Collectors.groupingBy(Account::getAccountType, Collectors.counting()));

        Map<String, Double> balanceByType = allAccounts.stream()
                .collect(Collectors.groupingBy(Account::getAccountType,
                        Collectors.summingDouble(Account::getBalance)));

        System.out.printf("  Total Accounts    : %d%n", allAccounts.size());
        System.out.printf("  Active Accounts   : %d%n", accountRepo.findActiveAccounts().size());
        System.out.printf("  Total Deposits    : $%.2f%n", accountRepo.getTotalDeposits());

        countByType.forEach((type, count) ->
                System.out.printf("  %-16s : %d accounts | Balance: $%.2f%n",
                        type, count, balanceByType.getOrDefault(type, 0.0)));

        // Optional + Stream - find richest account
        allAccounts.stream()
                .max(Comparator.comparingDouble(Account::getBalance))
                .ifPresent(a -> System.out.printf("  Highest Balance   : %s ($%.2f)%n",
                        a.getAccountHolder(), a.getBalance()));

        System.out.println("═".repeat(60) + "\n");
    }

    public AccountRepository getAccountRepo() { return accountRepo; }
}
