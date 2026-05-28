package com.bank.main;

import com.bank.exception.BankException;
import com.bank.model.*;
import com.bank.pattern.BankConfig;
import com.bank.pattern.ObserverFactory;
import com.bank.service.BankService;
import com.bank.service.FileReportService;
import com.bank.service.InterestScheduler;

import java.util.List;
import java.util.concurrent.Future;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║         JavaCore National Bank - Main Demo Runner           ║
 * ╠══════════════════════════════════════════════════════════════╣
 * ║  Concepts Demonstrated:                                     ║
 * ║  ✅ OOP         - Abstract classes, Inheritance, Polymorphism ║
 * ║  ✅ Encapsulation- Private fields, Getters/Setters           ║
 * ║  ✅ Generics    - Repository<T, ID>, Optional<T>            ║
 * ║  ✅ Collections  - HashMap, LinkedList, ArrayList, Streams   ║
 * ║  ✅ Exceptions  - Custom hierarchy, Checked exceptions       ║
 * ║  ✅ Enums       - Transaction.Type, Transaction.Status       ║
 * ║  ✅ Patterns    - Singleton, Observer, Factory               ║
 * ║  ✅ Threads     - ExecutorService, Future, CompletableFuture ║
 * ║  ✅ Atomic      - AtomicInteger for thread-safe counting     ║
 * ║  ✅ File I/O    - BufferedWriter, NIO Files, try-resources   ║
 * ║  ✅ Lambdas     - forEach, stream, filter, map, collect      ║
 * ╚══════════════════════════════════════════════════════════════╝
 */
public class BankDemo {

    public static void main(String[] args) {

        System.out.println("\n" + "╔" + "═".repeat(60) + "╗");
        System.out.println("║     JAVACORE NATIONAL BANK - SYSTEM BOOT                  ║");
        System.out.println("╚" + "═".repeat(60) + "╝");

        // ── 1. Singleton Pattern ──────────────────────────────────────
        BankConfig config = BankConfig.getInstance();
        System.out.println("\n🏦 Bank Config (Singleton): " + config);

        // ── 2. Service setup ──────────────────────────────────────────
        BankService bank = new BankService();

        // ── 3. Observer Pattern - register listeners ──────────────────
        System.out.println("\n👂 Registering observers (SMS, Email, Fraud Detection)...");
        bank.registerObserver(ObserverFactory.smsAlert());
        bank.registerObserver(ObserverFactory.emailReceipt());
        bank.registerObserver(ObserverFactory.fraudDetection());

        // ── 4. OOP: Polymorphism - different account types ────────────
        System.out.println("\n📋 Creating accounts...");
        SavingsAccount alice = new SavingsAccount("Alice Johnson", 5000.00);
        SavingsAccount bob   = new SavingsAccount("Bob Smith",     3000.00);
        CheckingAccount carol= new CheckingAccount("Carol White",  2000.00, 500.0);
        CheckingAccount dave = new CheckingAccount("Dave Brown",   8000.00, 1000.0);

        bank.createAccount(alice);
        bank.createAccount(bob);
        bank.createAccount(carol);
        bank.createAccount(dave);

        // ── 5. Banking operations + Exception handling ─────────────────
        System.out.println("\n💰 Performing transactions...");
        try {
            // Deposits - triggers observers (SMS + Email alert)
            bank.deposit(alice.getAccountNumber(), 2000.00);
            bank.deposit(bob.getAccountNumber(),   500.00);

            // Large transaction - triggers Fraud Detection observer!
            bank.deposit(dave.getAccountNumber(), 15000.00);

            // Withdrawals
            bank.withdraw(alice.getAccountNumber(), 1000.00);
            bank.withdraw(carol.getAccountNumber(), 500.00);

            // Transfer between accounts
            bank.transfer(alice.getAccountNumber(), bob.getAccountNumber(), 750.00);

            // ── 6. Custom Exception: Insufficient Funds ───────────────
            System.out.println("\n⚠️  Testing insufficient funds exception...");
            bank.withdraw(bob.getAccountNumber(), 999999.00); // Will throw!

        } catch (BankException e) {
            // Custom exception handling - prints errorCode + message
            System.out.println("  ❌ CAUGHT: " + e);
        }

        // ── 7. Account Statement (Streams + LinkedList) ───────────────
        try {
            bank.printStatement(alice.getAccountNumber());
        } catch (BankException e) {
            System.err.println("Statement error: " + e);
        }

        // ── 8. Bank-wide summary (Streams: groupingBy, max, sum) ──────
        bank.printBankSummary();

        // ── 9. Multithreading: ExecutorService + Future ───────────────
        System.out.println("═".repeat(60));
        System.out.println("  MULTITHREADING DEMO");
        System.out.println("═".repeat(60));

        InterestScheduler scheduler = new InterestScheduler(bank.getAccountRepo());

        // Callable + Future: submit async task and get result
        Future<Integer> interestResult = scheduler.applyInterestNow();
        try {
            int accountsProcessed = interestResult.get(); // blocks until done
            System.out.println("  Interest job result: " + accountsProcessed + " accounts.");
        } catch (Exception e) {
            System.err.println("  Interest job error: " + e.getMessage());
        }

        // CompletableFuture: parallel async processing
        try {
            scheduler.processAccountsInParallel();
        } catch (Exception e) {
            System.err.println("  Parallel processing error: " + e.getMessage());
        }

        scheduler.shutdown();

        // ── 10. File I/O: Save reports ────────────────────────────────
        System.out.println("\n" + "═".repeat(60));
        System.out.println("  FILE I/O DEMO");
        System.out.println("═".repeat(60));

        FileReportService reportService = new FileReportService();
        try {
            // Save account report (BufferedWriter - classic I/O)
            String accountReport = reportService.saveAccountReport(bank.getAccountRepo());

            // Save transaction log (NIO Files.writeString - modern I/O)
            List<com.bank.model.Transaction> aliceTxns =
                    bank.getTransactionHistory(alice.getAccountNumber());
            reportService.saveTransactionLog(alice.getAccountNumber(), aliceTxns);

            // Read and print the saved report
            reportService.printSavedReport(accountReport);

        } catch (Exception e) {
            System.err.println("File I/O error: " + e.getMessage());
        }

        // ── 11. Polymorphism in action ─────────────────────────────────
        System.out.println("\n" + "═".repeat(60));
        System.out.println("  POLYMORPHISM DEMO - calculateInterest()");
        System.out.println("═".repeat(60));

        // Same method call, different behavior per type (runtime polymorphism)
        List<Account> allAccounts = bank.getAccountRepo().findAll();
        allAccounts.forEach(acc ->
            System.out.printf("  %-12s | %-15s | Interest: $%.2f%n",
                    acc.getAccountType(), acc.getAccountHolder(), acc.calculateInterest())
        );

        System.out.println("\n✅ Bank demo complete. All Java concepts demonstrated!\n");
    }
}
