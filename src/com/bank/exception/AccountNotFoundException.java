package com.bank.exception;

public class AccountNotFoundException extends BankException {
    public AccountNotFoundException(String accountNumber) {
        super("ACC_404", "Account not found: " + accountNumber);
    }
}
