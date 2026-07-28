# Mini Banking System

Java + JDBC + MySQL console application for account management and
real-time fund transfers, built with explicit transaction control to
enforce ACID compliance.

## Architecture — 5 single-responsibility components

| # | Component | Package | Responsibility |
|---|-----------|---------|-----------------|
| 1 | `DBConnectionUtil` | `util` | Opens JDBC connections. The only class that knows the DB URL/credentials. |
| 2 | `AccountDAO` | `dao` | Reads/writes the `accounts` table. No business rules. |
| 3 | `TransactionDAO` | `dao` | Writes/reads the `transactions` audit table. |
| 4 | `TransactionService` | `service` | Business logic — deposit, withdraw, transfer, balance inquiry. Owns the commit/rollback boundary. |
| 5 | `BankApp` | `app` | Console menu. Only talks to the DAO/service layer — no JDBC code here. |

Because the console layer never touches JDBC directly, `TransactionService`
can be unit-tested (or reused behind a REST controller, a Swing UI, etc.)
without touching `BankApp` at all — that's the "tested and modified
independently of the console interface" part of the design.

## Why explicit commit/rollback instead of auto-commit

MySQL's default auto-commit mode treats every individual statement as its
own transaction. That's fine for a single INSERT, but a transfer is really
two writes — debit account A, credit account B — that must succeed or fail
**together**. With auto-commit left on, a failure after the debit half had
already committed would silently make money disappear.

Every method in `TransactionService` instead does:

```java
conn.setAutoCommit(false);   // 1. open an explicit transaction
try {
    // 2. do the reads/writes (account lookups + balance updates + audit log)
    conn.commit();            // 3. commit only if every step succeeded
} catch (SQLException e) {
    conn.rollback();          // 4. undo ALL partial writes on any failure
    throw e;
} finally {
    conn.setAutoCommit(true); // 5. restore default state, close connection
}
```

`transfer()` also locks both rows with `SELECT ... FOR UPDATE`, always in
ascending account-ID order, so two concurrent transfers touching the same
pair of accounts can't deadlock each other.

## The 4 transaction types

`DEPOSIT`, `WITHDRAWAL`, `TRANSFER`, and `BALANCE_INQUIRY` are each logged
to the `transactions` table (success **and** failure, e.g. insufficient
funds), so every account has a full auditable history via the mini
statement option.

## Setup

1. **Create the database:**
   ```bash
   mysql -u root -p < src/main/resources/schema.sql
   ```
   This creates the `mini_banking` database, the `accounts` and
   `transactions` tables, and seeds two demo accounts.

2. **Set your DB credentials** (defaults to `root`/`root` on localhost if
   you skip this):
   ```bash
   export DB_URL="jdbc:mysql://localhost:3306/mini_banking?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   export DB_USER="root"
   export DB_PASSWORD="your_password"
   ```

3. **Build and run** (requires Maven + JDK 17+):
   ```bash
   mvn clean package
   java -jar target/mini-banking-system.jar
   ```

## Sample session

```
=== Mini Banking System ===

1. Create Account
2. Deposit
3. Withdraw
4. Transfer
5. Balance Inquiry
6. Mini Statement
7. List All Accounts
8. Exit
Choose an option: 4
From Account ID: 1
To Account ID: 2
Amount to transfer: 250
Transfer of 250 from account 1 to 2 completed.
```

## Troubleshooting

**`Public Key Retrieval is not allowed`** — MySQL 8's default auth plugin
(`caching_sha2_password`) needs to send you its RSA public key to encrypt
your password over an unencrypted connection, and the driver blocks that
by default as a safety measure. Since this is local dev, not production,
`allowPublicKeyRetrieval=true` (already in the default URL above) tells
the driver it's fine to fetch it. For a real deployment, enable SSL
(`useSSL=true`) instead of allowing public key retrieval.

**`Access denied for user`** — your `DB_USER`/`DB_PASSWORD` don't match
what you set up in MySQL; double check them against your local install.

**`Unknown database 'mini_banking'`** — you haven't run `schema.sql` yet
(step 1 above).

## Project layout

```
mini-banking-system/
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/rahulvennu/minibanking/
    │   ├── util/DBConnectionUtil.java
    │   ├── model/Account.java
    │   ├── model/Transaction.java
    │   ├── model/TransactionType.java
    │   ├── dao/AccountDAO.java
    │   ├── dao/TransactionDAO.java
    │   ├── service/TransactionService.java
    │   └── app/BankApp.java
    └── resources/schema.sql
```
