package com.rahulvennu.minibanking.dao;

import com.rahulvennu.minibanking.model.Account;
import com.rahulvennu.minibanking.util.DBConnectionUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Component 2 of 5: data access for the accounts table.
 * Single responsibility — read and write Account rows. No business rules
 * (insufficient-funds checks, transfer orchestration, etc.) live here;
 * that belongs to TransactionService. Every method that participates in
 * a larger transaction accepts an external Connection so the caller
 * controls the commit/rollback boundary, instead of this class opening
 * and closing its own connections mid-transfer.
 */
public class AccountDAO {

    public Account createAccount(String accountHolder, BigDecimal openingBalance) throws SQLException {
        String sql = "INSERT INTO accounts (account_holder, balance) VALUES (?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, accountHolder);
            ps.setBigDecimal(2, openingBalance);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    return new Account(id, accountHolder, openingBalance, new Timestamp(System.currentTimeMillis()));
                }
            }
        }
        throw new SQLException("Account creation failed, no ID obtained");
    }

    public Optional<Account> findById(long accountId) throws SQLException {
        try (Connection conn = DBConnectionUtil.getConnection()) {
            return findById(conn, accountId);
        }
    }

    /** Overload used inside an existing transaction (e.g. mid-transfer). */
    public Optional<Account> findById(Connection conn, long accountId) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /** Read-only lookup that does not take a row lock — used for plain balance inquiries. */
    public Optional<Account> findByIdNoLock(long accountId) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Account> findAll() throws SQLException {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT * FROM accounts ORDER BY account_id";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                accounts.add(mapRow(rs));
            }
        }
        return accounts;
    }

    /**
     * Updates a balance as part of a caller-managed transaction. Deliberately
     * takes the Connection as a parameter — it never commits or rolls back
     * itself, since that decision belongs to whichever service method is
     * coordinating the wider transaction (e.g. a transfer touching two rows).
     */
    public void updateBalance(Connection conn, long accountId, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, newBalance);
            ps.setLong(2, accountId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Failed to update balance for account " + accountId);
            }
        }
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        return new Account(
                rs.getLong("account_id"),
                rs.getString("account_holder"),
                rs.getBigDecimal("balance"),
                rs.getTimestamp("created_at")
        );
    }
}
