package com.moneywise;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class MoneyWiseApp {

    public static void main(String[] args) {
        TransactionDAO dao = new TransactionDAO();
        TransactionService service = new TransactionService(dao);

        try {
            // 1. Add an income transaction
            Transaction salary = new Transaction(
                TransactionType.INCOME,
                new BigDecimal("25000.00"),
                LocalDate.now(),
                "Monthly salary",
                TransactionCategory.SALARY
            );
            service.addTransaction(salary);

            // 2. Add a valid expense transaction
            Transaction groceries = new Transaction(
                TransactionType.EXPENSE,
                new BigDecimal("1200.00"),
                LocalDate.now(),
                "Weekly groceries",
                TransactionCategory.FOOD
            );
            service.addTransaction(groceries);

            // 3. Test overspending guard (throws InsufficientBalanceException)
            Transaction bigExpense = new Transaction(
                TransactionType.EXPENSE,
                new BigDecimal("999999.00"),
                LocalDate.now(),
                "Too expensive",
                TransactionCategory.OTHER
            );
            service.addTransaction(bigExpense);

        } catch (InsufficientBalanceException | IllegalArgumentException e) {
            System.out.println("Validation / Balance check failed: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }

        // 4. Read balance, savings, and summaries through TransactionService
        try {
            System.out.println("Current Balance: ₹" + service.getBalance());
            LocalDate now = LocalDate.now();
            System.out.println("Monthly Savings: ₹" + service.getMonthlySavings(now.getMonthValue(), now.getYear()));

            Map<TransactionCategory, BigDecimal> byCategory =
                service.getCategoryWiseExpenses(now.getMonthValue(), now.getYear());
            System.out.println("Category Expenses: " + byCategory);

            List<Transaction> all = service.getAllTransactions();
            System.out.println("Total Transactions: " + all.size());
        } catch (IllegalArgumentException | SQLException e) {
            System.out.println("Could not fetch report: " + e.getMessage());
        }
    }
}