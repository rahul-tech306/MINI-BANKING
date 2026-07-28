package com.rahulvennu.minibanking.service;

import com.rahulvennu.minibanking.dao.AccountDAO;
import com.rahulvennu.minibanking.dao.TransactionDAO;
import com.rahulvennu.minibanking.model.Account;
import com.rahulvennu.minibanking.model.Transaction;
import com.rahulvennu.minibanking.model.TransactionType;
import com.rahulvennu.minibanking.util.DBConnectionUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Component 3 of 5: business/transaction logic.
 *
 * This is where ACID compliance is enforced explicitly rather than relying
 * on MySQL's default auto-commit mode. Auto-commit treats every single
 * statement as its own transaction — fine for a single UPDATE, but wrong
 * for a transfer, which is really "debit account A, credit account B" and
 * must succeed or fail as one atomic unit. If the credit half failed after
 * the debit half had already auto-committed, money would simply vanish.
 *
 * The pattern used in every method below:
 *   1. setAutoCommit(false)          — open an explicit transaction
 *   2. do the reads/writes
 *   3. commit()                      — only if every step succeeded
 *   4. rollback() in the catch block — undo partial writes on any failure
 *   5. restore autoCommit + close the connection in finally
 */
public class TransactionService {

    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    public BigDecimal deposit(long accountId, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        Connection conn = null;
        try {
            conn = DBConnectionUtil.getConnection();
            conn.setAutoCommit(false);

            Account account = accountDAO.findById(conn, accountId)
                    .orElseThrow(() -> new SQLException("Account " + accountId + " not found"));

            BigDecimal newBalance = account.getBalance().add(amount);
            accountDAO.updateBalance(conn, accountId, newBalance);

            transactionDAO.log(conn, new Transaction(accountId, null, TransactionType.DEPOSIT,
                    amount, newBalance, "SUCCESS"));

            conn.commit();
            return newBalance;

        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public BigDecimal withdraw(long accountId, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        Connection conn = null;
        try {
            conn = DBConnectionUtil.getConnection();
            conn.setAutoCommit(false);

            Account account = accountDAO.findById(conn, accountId)
                    .orElseThrow(() -> new SQLException("Account " + accountId + " not found"));

            if (account.getBalance().compareTo(amount) < 0) {
                // Insufficient funds is a business-rule failure, not a DB
                // error, but it still must roll back cleanly and be logged.
                transactionDAO.log(conn, new Transaction(accountId, null, TransactionType.WITHDRAWAL,
                        amount, account.getBalance(), "FAILED"));
                conn.commit(); // commit the FAILED audit row itself
                throw new IllegalStateException("Insufficient funds in account " + accountId);
            }

            BigDecimal newBalance = account.getBalance().subtract(amount);
            accountDAO.updateBalance(conn, accountId, newBalance);

            transactionDAO.log(conn, new Transaction(accountId, null, TransactionType.WITHDRAWAL,
                    amount, newBalance, "SUCCESS"));

            conn.commit();
            return newBalance;

        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Transfers funds between two accounts as a single atomic unit. This is
     * the method the "real-time fund transfers" resume bullet describes —
     * both the debit and the credit either land together or neither does.
     */
    public void transfer(long fromAccountId, long toAccountId, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        if (fromAccountId == toAccountId) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        Connection conn = null;
        try {
            conn = DBConnectionUtil.getConnection();
            conn.setAutoCommit(false);

            // Lock rows in a consistent order (lower account_id first) to
            // avoid two concurrent transfers deadlocking on each other.
            long firstLock = Math.min(fromAccountId, toAccountId);
            long secondLock = Math.max(fromAccountId, toAccountId);
            accountDAO.findById(conn, firstLock);
            accountDAO.findById(conn, secondLock);

            Account fromAccount = accountDAO.findById(conn, fromAccountId)
                    .orElseThrow(() -> new SQLException("Source account " + fromAccountId + " not found"));
            Account toAccount = accountDAO.findById(conn, toAccountId)
                    .orElseThrow(() -> new SQLException("Destination account " + toAccountId + " not found"));

            if (fromAccount.getBalance().compareTo(amount) < 0) {
                transactionDAO.log(conn, new Transaction(fromAccountId, toAccountId, TransactionType.TRANSFER,
                        amount, fromAccount.getBalance(), "FAILED"));
                conn.commit();
                throw new IllegalStateException("Insufficient funds in account " + fromAccountId);
            }

            BigDecimal newFromBalance = fromAccount.getBalance().subtract(amount);
            BigDecimal newToBalance = toAccount.getBalance().add(amount);

            accountDAO.updateBalance(conn, fromAccountId, newFromBalance);
            accountDAO.updateBalance(conn, toAccountId, newToBalance);

            transactionDAO.log(conn, new Transaction(fromAccountId, toAccountId, TransactionType.TRANSFER,
                    amount, newFromBalance, "SUCCESS"));

            conn.commit();

        } catch (SQLException e) {
            // If anything above threw mid-transfer — e.g. the credit UPDATE
            // fails after the debit UPDATE already ran in this same
            // transaction — rollback undoes BOTH writes, not just the one
            // that failed. That's the entire point of doing this explicitly
            // instead of trusting auto-commit.
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public BigDecimal balanceInquiry(long accountId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnectionUtil.getConnection();
            conn.setAutoCommit(false);

            Account account = accountDAO.findById(conn, accountId)
                    .orElseThrow(() -> new SQLException("Account " + accountId + " not found"));

            transactionDAO.log(conn, new Transaction(accountId, null, TransactionType.BALANCE_INQUIRY,
                    BigDecimal.ZERO, account.getBalance(), "SUCCESS"));

            conn.commit();
            return account.getBalance();

        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public List<Transaction> miniStatement(long accountId) throws SQLException {
        return transactionDAO.findByAccountId(accountId);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.err.println("Rollback failed: " + ex.getMessage());
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ex) {
                System.err.println("Failed to close connection: " + ex.getMessage());
            }
        }
    }
}
