package com.moneywise;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TransactionDAO {

    public void saveTransaction(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (transaction_type, amount, transaction_date, description, category) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, transaction.getType().name());
            pstmt.setBigDecimal(2, transaction.getAmount());
            pstmt.setDate(3, java.sql.Date.valueOf(transaction.getDate()));
            pstmt.setString(4, transaction.getDescription());
            pstmt.setString(5, transaction.getCategory().name());

            pstmt.executeUpdate();
        }
    }

    public List<Transaction> getAllTransactions() throws SQLException {
        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT transaction_type, amount, transaction_date, description, category "
                + "FROM transactions ORDER BY transaction_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                transactions.add(mapRow(rs));
            }
        }

        return transactions;
    }

    public void updateTransaction(int id, BigDecimal amount) throws SQLException {
        String sql = "UPDATE transactions SET amount = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBigDecimal(1, amount);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        }
    }

    public void deleteTransaction(int id) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    public BigDecimal getBalance() throws SQLException {
        String sql = "SELECT SUM(CASE " +
                     "WHEN transaction_type = 'INCOME' THEN amount " +
                     "WHEN transaction_type = 'EXPENSE' THEN -amount " +
                     "END) AS balance FROM transactions";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                BigDecimal answer = rs.getBigDecimal("balance");
                return answer != null ? answer : BigDecimal.ZERO;
            }
        }

        return BigDecimal.ZERO;
    }

    public BigDecimal getMonthlyIncome(int month, int year) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total " +
                     "FROM transactions " +
                     "WHERE transaction_type = 'INCOME' " +
                     "AND MONTH(transaction_date) = ? " +
                     "AND YEAR(transaction_date) = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, month);
            pstmt.setInt(2, year);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }
        }

        return BigDecimal.ZERO;
    }

    public BigDecimal getMonthlyExpense(int month, int year) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total " +
                     "FROM transactions " +
                     "WHERE transaction_type = 'EXPENSE' " +
                     "AND MONTH(transaction_date) = ? " +
                     "AND YEAR(transaction_date) = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, month);
            pstmt.setInt(2, year);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }
        }

        return BigDecimal.ZERO;
    }

    public BigDecimal getMonthlySavings(int month, int year) throws SQLException {
        return getMonthlyIncome(month, year).subtract(getMonthlyExpense(month, year));
    }

    public List<Transaction> getTransactionsByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();

        String query = """
                SELECT transaction_type, amount, transaction_date, description, category
                FROM transactions
                WHERE transaction_date BETWEEN ? AND ?
                ORDER BY transaction_date
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setDate(1, java.sql.Date.valueOf(startDate));
            ps.setDate(2, java.sql.Date.valueOf(endDate));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRow(rs));
                }
            }
        }

        return transactions;
    }

    public Map<TransactionCategory, BigDecimal> getCategoryWiseExpenses(int month, int year) throws SQLException {
        Map<TransactionCategory, BigDecimal> expenses = new HashMap<>();

        String query = """
                SELECT category, SUM(amount) AS total
                FROM transactions
                WHERE transaction_type = 'EXPENSE'
                AND MONTH(transaction_date) = ?
                AND YEAR(transaction_date) = ?
                GROUP BY category
                ORDER BY total DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, month);
            ps.setInt(2, year);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TransactionCategory category = TransactionCategory.valueOf(rs.getString("category"));
                    BigDecimal amount = rs.getBigDecimal("total");
                    expenses.put(category, amount);
                }
            }
        }

        return expenses;
    }

    public List<Transaction> searchByDescription(String keyword) throws SQLException {
        List<Transaction> results = new ArrayList<>();

        String sql = "SELECT transaction_type, amount, transaction_date, description, category " +
                     "FROM transactions " +
                     "WHERE description LIKE ? " +
                     "ORDER BY transaction_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + keyword + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }

        return results;
    }

    public List<Transaction> searchByCategory(TransactionCategory category) throws SQLException {
        List<Transaction> results = new ArrayList<>();

        String sql = "SELECT transaction_type, amount, transaction_date, description, category " +
                     "FROM transactions " +
                     "WHERE category = ? " +
                     "ORDER BY transaction_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, category.name());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }

        return results;
    }

    public List<Transaction> searchByType(TransactionType type) throws SQLException {
        List<Transaction> results = new ArrayList<>();

        String sql = "SELECT transaction_type, amount, transaction_date, description, category " +
                     "FROM transactions " +
                     "WHERE transaction_type = ? " +
                     "ORDER BY transaction_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, type.name());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }

        return results;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        return new Transaction(
            TransactionType.valueOf(rs.getString("transaction_type")),
            rs.getBigDecimal("amount"),
            rs.getDate("transaction_date").toLocalDate(),
            rs.getString("description"),
            TransactionCategory.valueOf(rs.getString("category"))
        );
    }
}