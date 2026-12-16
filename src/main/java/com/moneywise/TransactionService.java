package com.moneywise;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class TransactionService {

    private final TransactionDAO transactionDAO;

    public TransactionService(TransactionDAO transactionDAO) {
        if (transactionDAO == null) {
            throw new IllegalArgumentException("TransactionDAO cannot be null.");
        }
        this.transactionDAO = transactionDAO;
    }

    public void addTransaction(Transaction transaction) throws SQLException {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null.");
        }
        if (transaction.getAmount() == null || transaction.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (transaction.getType() == TransactionType.EXPENSE) {
            BigDecimal currentBalance = transactionDAO.getBalance();
            if (currentBalance.compareTo(transaction.getAmount()) < 0) {
                throw new InsufficientBalanceException("Income is less than this expense amount.");
            }
        }

        transactionDAO.saveTransaction(transaction);
    }

    public List<Transaction> getAllTransactions() throws SQLException {
        return transactionDAO.getAllTransactions();
    }

    public void updateTransactionAmount(int id, BigDecimal amount) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Transaction ID must be positive.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        transactionDAO.updateTransaction(id, amount);
    }

    public void deleteTransaction(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Transaction ID must be positive.");
        }
        transactionDAO.deleteTransaction(id);
    }

    public BigDecimal getBalance() throws SQLException {
        return transactionDAO.getBalance();
    }

    public BigDecimal getMonthlySavings(int month, int year) throws SQLException {
        validateMonthYear(month, year);
        return transactionDAO.getMonthlySavings(month, year);
    }

    public Map<TransactionCategory, BigDecimal> getCategoryWiseExpenses(int month, int year) throws SQLException {
        validateMonthYear(month, year);
        return transactionDAO.getCategoryWiseExpenses(month, year);
    }

    public List<Transaction> getTransactionsByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date cannot be null.");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }
        return transactionDAO.getTransactionsByDateRange(startDate, endDate);
    }

    public List<Transaction> searchByDescription(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Search keyword cannot be empty.");
        }
        return transactionDAO.searchByDescription(keyword.trim());
    }

    public List<Transaction> searchByCategory(TransactionCategory category) throws SQLException {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null.");
        }
        return transactionDAO.searchByCategory(category);
    }

    public List<Transaction> searchByType(TransactionType type) throws SQLException {
        if (type == null) {
            throw new IllegalArgumentException("Transaction type cannot be null.");
        }
        return transactionDAO.searchByType(type);
    }

    private void validateMonthYear(int month, int year) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12.");
        }
        if (year <= 0) {
            throw new IllegalArgumentException("Year must be positive.");
        }
    }
}