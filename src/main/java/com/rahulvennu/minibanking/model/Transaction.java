package com.rahulvennu.minibanking.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Represents one row in the transactions audit table — the record of
 * what happened, independent of the account balance itself.
 */
public class Transaction {

    private long transactionId;
    private long accountId;
    private Long targetAccountId; // nullable — only set for TRANSFER
    private TransactionType type;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String status; // SUCCESS or FAILED
    private Timestamp createdAt;

    public Transaction() {
    }

    public Transaction(long accountId, Long targetAccountId, TransactionType type,
                        BigDecimal amount, BigDecimal balanceAfter, String status) {
        this.accountId = accountId;
        this.targetAccountId = targetAccountId;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.status = status;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(long transactionId) {
        this.transactionId = transactionId;
    }

    public long getAccountId() {
        return accountId;
    }

    public void setAccountId(long accountId) {
        this.accountId = accountId;
    }

    public Long getTargetAccountId() {
        return targetAccountId;
    }

    public void setTargetAccountId(Long targetAccountId) {
        this.targetAccountId = targetAccountId;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        String target = targetAccountId != null ? " -> Acct #" + targetAccountId : "";
        return String.format("[%s] %-16s %-10s Amount: %-10s Balance After: %-10s%s",
                createdAt, type, status, amount, balanceAfter, target);
    }
}
