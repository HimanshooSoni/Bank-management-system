package com.bank.service;

import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.util.AccountRepository;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * FileReportService - Saves bank reports to files.
 *
 * Demonstrates:
 * - File I/O (BufferedWriter, FileWriter)
 * - NIO (Files, Paths) - modern Java file handling
 * - Try-with-resources (AutoCloseable) - prevents resource leaks
 * - String formatting for reports
 */
public class FileReportService {

    private static final String REPORTS_DIR = "reports";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public FileReportService() {
        // Create reports directory if it doesn't exist (NIO)
        try {
            Files.createDirectories(Paths.get(REPORTS_DIR));
        } catch (IOException e) {
            System.err.println("Warning: Could not create reports directory: " + e.getMessage());
        }
    }

    /**
     * Save account summary using BufferedWriter (classic I/O).
     * Demonstrates: try-with-resources (auto-closes stream on exit/error)
     */
    public String saveAccountReport(AccountRepository repo) throws IOException {
        String filename = REPORTS_DIR + "/accounts_" + LocalDateTime.now().format(FORMATTER) + ".txt";

        // try-with-resources: automatically closes BufferedWriter
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("═".repeat(70));
            writer.newLine();
            writer.write("  BANK ACCOUNT REPORT - Generated: " + LocalDateTime.now());
            writer.newLine();
            writer.write("═".repeat(70));
            writer.newLine();

            List<Account> accounts = repo.findAll();
            for (Account acc : accounts) {
                writer.write(acc.toString());
                writer.newLine();
            }

            writer.write("─".repeat(70));
            writer.newLine();
            writer.write(String.format("  Total accounts: %d | Total balance: $%.2f",
                    accounts.size(), repo.getTotalDeposits()));
            writer.newLine();
        }
        // Writer is automatically closed here even if exception occurs

        System.out.println("📄 Account report saved: " + filename);
        return filename;
    }

    /**
     * Save transaction log using NIO (Files.write) - simpler modern approach.
     */
    public String saveTransactionLog(String accountNumber, List<Transaction> txns) throws IOException {
        String filename = REPORTS_DIR + "/txn_" + accountNumber + "_"
                + LocalDateTime.now().format(FORMATTER) + ".txt";

        StringBuilder sb = new StringBuilder();
        sb.append("TRANSACTION LOG FOR: ").append(accountNumber).append("\n");
        sb.append("─".repeat(80)).append("\n");
        txns.forEach(t -> sb.append(t).append("\n"));

        // NIO Files.write - clean, one-liner file write
        Files.writeString(Paths.get(filename), sb.toString());

        System.out.println("📄 Transaction log saved: " + filename);
        return filename;
    }

    /**
     * Read a saved report back - demonstrates FileReader / BufferedReader.
     */
    public void printSavedReport(String filename) throws IOException {
        System.out.println("\n📖 Reading report: " + filename);
        System.out.println("─".repeat(70));

        // try-with-resources with BufferedReader
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }
    }
}
