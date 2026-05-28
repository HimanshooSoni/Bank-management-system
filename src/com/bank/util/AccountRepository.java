package com.bank.util;

import com.bank.model.Account;

import java.util.*;
import java.util.stream.Collectors;

/**
 * In-memory Account Repository.
 * Demonstrates: Generics implementation, HashMap, Collections, Streams, Optional
 */
public class AccountRepository implements Repository<Account, String> {

    // HashMap for O(1) lookup by account number
    private final Map<String, Account> store = new HashMap<>();

    @Override
    public void save(Account account) {
        store.put(account.getAccountNumber(), account);
    }

    @Override
    public Optional<Account> findById(String accountNumber) {
        // Optional - avoids NullPointerException (modern Java best practice)
        return Optional.ofNullable(store.get(accountNumber));
    }

    @Override
    public List<Account> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(String accountNumber) {
        store.remove(accountNumber);
    }

    @Override
    public boolean exists(String accountNumber) {
        return store.containsKey(accountNumber);
    }

    @Override
    public int count() {
        return store.size();
    }

    // Additional query methods using Streams
    public List<Account> findByHolder(String holderName) {
        return store.values().stream()
                .filter(a -> a.getAccountHolder().equalsIgnoreCase(holderName))
                .collect(Collectors.toList());
    }

    public List<Account> findActiveAccounts() {
        return store.values().stream()
                .filter(Account::isActive)
                .collect(Collectors.toList());
    }

    public double getTotalDeposits() {
        return store.values().stream()
                .mapToDouble(Account::getBalance)
                .sum();
    }
}
