package com.rahulvennu.minibanking.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Plain data holder for an account row. Deliberately has no JDBC or
 * business logic in it — that separation is what lets AccountDAO and
 * TransactionService be tested independently of each other.
 */
public class Account {

    private long accountId;
    private String accountHolder;
    private BigDecimal balance;
    private Timestamp createdAt;

    public Account() {
    }

    public Account(long accountId, String accountHolder, BigDecimal balance, Timestamp createdAt) {
        this.accountId = accountId;
        this.accountHolder = accountHolder;
        this.balance = balance;
        this.createdAt = createdAt;
    }

    public long getAccountId() {
        return accountId;
    }

    public void setAccountId(long accountId) {
        this.accountId = accountId;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public void setAccountHolder(String accountHolder) {
        this.accountHolder = accountHolder;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("Account #%d | %-20s | Balance: %s", accountId, accountHolder, balance);
    }
}
