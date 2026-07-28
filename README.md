# Mini Banking System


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
