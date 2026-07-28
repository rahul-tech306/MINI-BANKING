package com.rahulvennu.minibanking.dao;

import com.rahulvennu.minibanking.model.Transaction;
import com.rahulvennu.minibanking.util.DBConnectionUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Persists rows to the transactions audit table. Kept separate from
 * AccountDAO because the two tables have different write patterns and
 * different callers (audit history is read far more than accounts are
 * bulk-listed), and separating them means a schema change to one
 * doesn't ripple into the other's tests.
 */
public class TransactionDAO {

    public void log(Connection conn, Transaction txn) throws SQLException {
        String sql = "INSERT INTO transactions " +
                "(account_id, target_account_id, transaction_type, amount, balance_after, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, txn.getAccountId());
            if (txn.getTargetAccountId() != null) {
                ps.setLong(2, txn.getTargetAccountId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            ps.setString(3, txn.getType().name());
            ps.setBigDecimal(4, txn.getAmount());
            ps.setBigDecimal(5, txn.getBalanceAfter());
            ps.setString(6, txn.getStatus());
            ps.executeUpdate();
        }
    }

    public List<Transaction> findByAccountId(long accountId) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY transaction_id DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRow(rs));
                }
            }
        }
        return transactions;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction txn = new Transaction();
        txn.setTransactionId(rs.getLong("transaction_id"));
        txn.setAccountId(rs.getLong("account_id"));
        long target = rs.getLong("target_account_id");
        txn.setTargetAccountId(rs.wasNull() ? null : target);
        txn.setType(com.rahulvennu.minibanking.model.TransactionType.valueOf(rs.getString("transaction_type")));
        txn.setAmount(rs.getBigDecimal("amount"));
        txn.setBalanceAfter(rs.getBigDecimal("balance_after"));
        txn.setStatus(rs.getString("status"));
        txn.setCreatedAt(rs.getTimestamp("created_at"));
        return txn;
    }
}
