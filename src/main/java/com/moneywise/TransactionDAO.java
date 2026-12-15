package com.moneywise;
import java.sql.Connection;
import java.util.Map;
import java.util.HashMap;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.sql.ResultSet;
public class TransactionDAO {

    public void saveTransaction(Transaction transaction) throws SQLException {
    	
    	if(transaction == null ) {
    		throw new IllegalArgumentException("Transaction cannot be null.");
    	}
    	if (transaction.getType() == TransactionType.EXPENSE) {
            BigDecimal currentBalance = getBalance();
            if (currentBalance.compareTo(transaction.getAmount()) < 0) {
                throw new InsufficientBalanceException("Income is less than this expense amount.");
            }
        }
        // The ? marks are placeholder to prevent SQL injection hacking
        String sql = "INSERT INTO transactions (transaction_type, amount, transaction_date, description, category) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, transaction.getType().name());
            pstmt.setBigDecimal(2, transaction.getAmount());
            pstmt.setDate(3, java.sql.Date.valueOf(transaction.getDate())); // Converts Java date to SQL date
            pstmt.setString(4, transaction.getDescription());
            pstmt.setString(5, transaction.getCategory().name());

            pstmt.executeUpdate();
            System.out.println("Successfully saved to database: " + transaction.getDescription());

        } catch (SQLException e) {
            System.out.println("Failed to save transaction.");
            e.printStackTrace();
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

                Transaction transaction = new Transaction(
                    TransactionType.valueOf(rs.getString("transaction_type")),
                    rs.getBigDecimal("amount"),
                    rs.getDate("transaction_date").toLocalDate(),
                    rs.getString("description"),
                    TransactionCategory.valueOf(rs.getString("category"))
                );

                transactions.add(transaction);
            }
        }

        return transactions;
    }
    
    // update 
    
    public void updateTransaction(int id, BigDecimal amount) throws SQLException {

        String sql = "UPDATE transactions SET amount = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBigDecimal(1, amount);
            pstmt.setInt(2, id);

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                System.out.println("Transaction updated successfully!");
            } else {
                System.out.println("Transaction ID not found!");
            }
        }
    }
    
    public void deleteTransaction(int id) throws SQLException {

        String sql = "DELETE FROM transactions where id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                System.out.println("Transaction deleted successfully!");
            } else {
                System.out.println("Transaction ID not found!");
            }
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

                if (answer == null) {
                    return BigDecimal.ZERO;
                }

                return answer;
            }
        }

        return BigDecimal.ZERO;
    }
    
    
    // MONTHLY INCOME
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
    
    
    
    // MONTHLY EXPENSE
    
    
    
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
    
    // sorting according to time
    
    public List<Transaction> getTransactionsByDateRange(
            LocalDate startDate, LocalDate endDate) {

        List<Transaction> transactions = new ArrayList<>();

        String query = """
                SELECT *
                FROM transactions
                WHERE transaction_date BETWEEN ? AND ?
                ORDER BY transaction_date
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setDate(1, java.sql.Date.valueOf(startDate));
            ps.setDate(2, java.sql.Date.valueOf(endDate));

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Transaction transaction = new Transaction(
                        TransactionType.valueOf(rs.getString("transaction_type")),
                        rs.getBigDecimal("amount"),
                        rs.getDate("transaction_date").toLocalDate(),
                        rs.getString("description"),
                        TransactionCategory.valueOf(rs.getString("category"))
                );

                transactions.add(transaction);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return transactions;
    }
    
    
    
    // MONTHLY SAVING
    
    public BigDecimal getMonthlySavings(int month, int year) throws SQLException {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12.");
        }
        if (year <= 0) {
            throw new IllegalArgumentException("Year must be a positive number.");
        }

        BigDecimal income = getMonthlyIncome(month, year);
        BigDecimal expense = getMonthlyExpense(month, year);

        return income.subtract(expense);
    }
    
    
   public  Map<TransactionCategory,BigDecimal> getCategoryWiseExpenses(int month, int year){
	     Map<TransactionCategory,BigDecimal> expenses = new HashMap<>();
	    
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
	    	 ResultSet rs =  ps.executeQuery();
	    	 while(rs.next()) {
	    		   TransactionCategory category =
	                       TransactionCategory.valueOf(rs.getString("category"));
	    		            BigDecimal amount = rs.getBigDecimal("total");
	    		            expenses.put(category, amount);
	    	 }
	    	 
	     } catch(SQLException e) {
	    	 e.printStackTrace();
	     }
	     return expenses;
   }
   // search by description
   
   public List<Transaction> searchByDescription(String keyword) throws SQLException {
	    List<Transaction> results = new ArrayList<>();
	  
	    if (keyword == null || keyword.trim().isEmpty()) {
	        throw new IllegalArgumentException("Search keyword cannot be empty.");
	    }
	    
	    String sql = "SELECT transaction_type, amount, transaction_date, description, category " +
	                 "FROM transactions " +
	                 "WHERE description LIKE ? " +
	                 "ORDER BY transaction_date DESC";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement pstmt = conn.prepareStatement(sql)) {

	        pstmt.setString(1, "%" + keyword.trim() + "%");

	        try (ResultSet rs = pstmt.executeQuery()) {
	            while (rs.next()) {
	                Transaction transaction = new Transaction(
	                    TransactionType.valueOf(rs.getString("transaction_type")),
	                    rs.getBigDecimal("amount"),
	                    rs.getDate("transaction_date").toLocalDate(),
	                    rs.getString("description"),
	                    TransactionCategory.valueOf(rs.getString("category"))
	                );
	                results.add(transaction);
	            }
	        }
	    } 
  
	    return results;
	}
   
   // search by category
   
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
	                Transaction transaction = new Transaction(
	                    TransactionType.valueOf(rs.getString("transaction_type")),
	                    rs.getBigDecimal("amount"),
	                    rs.getDate("transaction_date").toLocalDate(),
	                    rs.getString("description"),
	                    TransactionCategory.valueOf(rs.getString("category"))
	                );
	                results.add(transaction);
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
	                Transaction transaction = new Transaction(
	                    TransactionType.valueOf(rs.getString("transaction_type")),
	                    rs.getBigDecimal("amount"),
	                    rs.getDate("transaction_date").toLocalDate(),
	                    rs.getString("description"),
	                    TransactionCategory.valueOf(rs.getString("category"))
	                );
	                results.add(transaction);
	            }
	        }
	    }

	    return results;
	}
}