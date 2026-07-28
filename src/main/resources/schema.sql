-- Mini Banking System schema
-- Run this once against your MySQL server before starting the app:
--   mysql -u root -p < src/main/resources/schema.sql

CREATE DATABASE IF NOT EXISTS mini_banking;
USE mini_banking;

DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS accounts;

CREATE TABLE accounts (
    account_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_holder   VARCHAR(100) NOT NULL,
    balance          DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- transaction_type: DEPOSIT, WITHDRAWAL, TRANSFER, BALANCE_INQUIRY
-- target_account_id is only populated for TRANSFER rows
-- status: SUCCESS or FAILED (failed rows are logged after rollback for auditing)
CREATE TABLE transactions (
    transaction_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id         BIGINT NOT NULL,
    target_account_id  BIGINT NULL,
    transaction_type   VARCHAR(20) NOT NULL,
    amount             DECIMAL(15,2) NOT NULL,
    balance_after       DECIMAL(15,2) NOT NULL,
    status              VARCHAR(10) NOT NULL,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_txn_account FOREIGN KEY (account_id) REFERENCES accounts(account_id),
    CONSTRAINT fk_txn_target_account FOREIGN KEY (target_account_id) REFERENCES accounts(account_id)
) ENGINE=InnoDB;

-- A couple of seed accounts to try transfers immediately
INSERT INTO accounts (account_holder, balance) VALUES
    ('Rahul Vennu', 5000.00),
    ('Test Payee', 1000.00);
