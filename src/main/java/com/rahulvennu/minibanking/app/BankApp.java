package com.rahulvennu.minibanking.app;

import com.rahulvennu.minibanking.dao.AccountDAO;
import com.rahulvennu.minibanking.model.Account;
import com.rahulvennu.minibanking.model.Transaction;
import com.rahulvennu.minibanking.service.TransactionService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;


public class BankApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final AccountDAO accountDAO = new AccountDAO();
    private static final TransactionService transactionService = new TransactionService();

    public static void main(String[] args) {
        System.out.println("=== Mini Banking System ===");
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> createAccount();
                    case "2" -> deposit();
                    case "3" -> withdraw();
                    case "4" -> transfer();
                    case "5" -> balanceInquiry();
                    case "6" -> miniStatement();
                    case "7" -> listAccounts();
                    case "8" -> {
                        running = false;
                        System.out.println("Goodbye!");
                    }
                    default -> System.out.println("Invalid option, try again.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                // business-rule failures (bad input, insufficient funds)
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n1. Create Account");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Transfer");
        System.out.println("5. Balance Inquiry");
        System.out.println("6. Mini Statement");
        System.out.println("7. List All Accounts");
        System.out.println("8. Exit");
        System.out.print("Choose an option: ");
    }

    private static void createAccount() throws SQLException {
        System.out.print("Account holder name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Opening balance: ");
        BigDecimal opening = new BigDecimal(scanner.nextLine().trim());

        Account account = accountDAO.createAccount(name, opening);
        System.out.println("Created " + account);
    }

    private static void deposit() throws SQLException {
        long accountId = readLong("Account ID: ");
        BigDecimal amount = readAmount("Amount to deposit: ");
        BigDecimal newBalance = transactionService.deposit(accountId, amount);
        System.out.println("Deposit successful. New balance: " + newBalance);
    }

    private static void withdraw() throws SQLException {
        long accountId = readLong("Account ID: ");
        BigDecimal amount = readAmount("Amount to withdraw: ");
        BigDecimal newBalance = transactionService.withdraw(accountId, amount);
        System.out.println("Withdrawal successful. New balance: " + newBalance);
    }

    private static void transfer() throws SQLException {
        long fromId = readLong("From Account ID: ");
        long toId = readLong("To Account ID: ");
        BigDecimal amount = readAmount("Amount to transfer: ");
        transactionService.transfer(fromId, toId, amount);
        System.out.println("Transfer of " + amount + " from account " + fromId + " to " + toId + " completed.");
    }

    private static void balanceInquiry() throws SQLException {
        long accountId = readLong("Account ID: ");
        BigDecimal balance = transactionService.balanceInquiry(accountId);
        System.out.println("Current balance: " + balance);
    }

    private static void miniStatement() throws SQLException {
        long accountId = readLong("Account ID: ");
        List<Transaction> history = transactionService.miniStatement(accountId);
        if (history.isEmpty()) {
            System.out.println("No transactions found for this account.");
            return;
        }
        System.out.println("--- Mini Statement (Account #" + accountId + ") ---");
        history.forEach(System.out::println);
    }

    private static void listAccounts() throws SQLException {
        List<Account> accounts = accountDAO.findAll();
        accounts.forEach(System.out::println);
    }

    private static long readLong(String prompt) {
        System.out.print(prompt);
        return Long.parseLong(scanner.nextLine().trim());
    }

    private static BigDecimal readAmount(String prompt) {
        System.out.print(prompt);
        return new BigDecimal(scanner.nextLine().trim());
    }
}
