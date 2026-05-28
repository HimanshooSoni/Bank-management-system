package com.bank.service;

import com.bank.model.Account;
import com.bank.model.SavingsAccount;
import com.bank.util.AccountRepository;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * InterestScheduler - Runs interest calculations on a background thread.
 *
 * Demonstrates:
 * - Multithreading (ExecutorService, ScheduledExecutorService)
 * - Runnable / Callable
 * - AtomicInteger (thread-safe counter)
 * - Future (async result)
 * - Thread lifecycle management
 */
public class InterestScheduler {

    private final AccountRepository accountRepo;
    private final ScheduledExecutorService scheduler;
    private final ExecutorService workerPool;

    // AtomicInteger - thread-safe without synchronized
    private final AtomicInteger interestJobCount = new AtomicInteger(0);

    public InterestScheduler(AccountRepository accountRepo) {
        this.accountRepo = accountRepo;
        // Single-thread scheduler for periodic tasks
        this.scheduler   = Executors.newSingleThreadScheduledExecutor(
                r -> new Thread(r, "InterestScheduler-Thread"));
        // Pool of 3 worker threads for parallel account processing
        this.workerPool  = Executors.newFixedThreadPool(3,
                r -> new Thread(r, "InterestWorker-" + interestJobCount.incrementAndGet()));
    }

    /**
     * Demonstrates Callable + Future: submit a task and get its result later.
     */
    public Future<Integer> applyInterestNow() {
        // Callable returns a value (unlike Runnable)
        Callable<Integer> interestTask = () -> {
            System.out.println("\n⏰ [" + Thread.currentThread().getName() + "] Running interest job...");
            List<Account> accounts = accountRepo.findActiveAccounts();
            int count = 0;

            for (Account acc : accounts) {
                if (acc instanceof SavingsAccount savingsAcc) { // Pattern matching (Java 16+)
                    savingsAcc.applyInterest();
                    count++;
                }
            }

            System.out.printf("  ✅ Interest applied to %d savings accounts.%n", count);
            return count;
        };

        return workerPool.submit(interestTask);
    }

    /**
     * Schedule interest to run every N seconds (simulates monthly batch job).
     * Demonstrates: ScheduledExecutorService, Runnable lambda
     */
    public ScheduledFuture<?> scheduleMonthlyInterest(long intervalSeconds) {
        System.out.printf("%n📅 Scheduling monthly interest every %d seconds...%n", intervalSeconds);

        Runnable periodicTask = () -> {
            System.out.println("\n🔁 [Scheduled] Monthly interest calculation running...");
            Future<Integer> result = applyInterestNow();
            try {
                System.out.println("   Applied to " + result.get() + " accounts.");
            } catch (Exception e) {
                System.err.println("   Interest job failed: " + e.getMessage());
            }
        };

        return scheduler.scheduleAtFixedRate(periodicTask, 0, intervalSeconds, TimeUnit.SECONDS);
    }

    /**
     * Demonstrates parallel processing with CompletableFuture.
     */
    public void processAccountsInParallel() throws Exception {
        System.out.println("\n🚀 Processing accounts in parallel...");
        List<Account> accounts = accountRepo.findAll();

        // CompletableFuture - modern async programming
        List<CompletableFuture<String>> futures = accounts.stream()
                .map(acc -> CompletableFuture.supplyAsync(() -> {
                    // Simulate processing time
                    try { Thread.sleep(50); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                    return String.format("Processed: %s (%.2f)", acc.getAccountNumber(), acc.getBalance());
                }, workerPool))
                .toList();

        // Wait for all to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        futures.forEach(f -> {
            try { System.out.println("  " + f.get()); }
            catch (Exception e) { System.err.println("  Error: " + e.getMessage()); }
        });

        System.out.println("  ✅ Parallel processing complete.");
    }

    public void shutdown() {
        scheduler.shutdown();
        workerPool.shutdown();
        try {
            if (!workerPool.awaitTermination(5, TimeUnit.SECONDS)) {
                workerPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            workerPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
        System.out.println("\n🛑 InterestScheduler shutdown complete.");
    }

    public int getJobCount() { return interestJobCount.get(); }
}
