
package com.moneywise;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
public class MoneyWiseApp {

    public static void main(String[] args) {
        List<Transaction> transactions = new ArrayList<>();
        
       
        
        
//        
        TransactionDAO dao = new TransactionDAO();
        try {
            Transaction bigExpense = new Transaction(
                TransactionType.EXPENSE,
                new BigDecimal("99999999999999999"),
                LocalDate.now(),
                "Too big expense",
                TransactionCategory.SHOPPING
            );
            dao.saveTransaction(bigExpense);
        } catch (InsufficientBalanceException e) {
            System.out.println("Popup message: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error while saving transaction.");
            e.printStackTrace();
        }
//        
//        try {
//            List<Transaction> allTransactions = dao.getAllTransactions();
//
//            System.out.println("\n----- ALL TRANSACTIONS -----");
//
//            for (Transaction t : allTransactions) {
//                System.out.println(
//                    t.getType() + " | " +
//                    t.getAmount() + " | " +
//                    t.getDate() + " | " +
//                    t.getDescription() + " | " +
////                    t.getCategory()
////                );
////            }
////
////        } catch (SQLException e) {
////            System.out.println("Unable to fetch transactions.");
////            e.printStackTrace();
////        }
//        
////        try {
////            dao.updateTransaction(5, new BigDecimal("700"));
////        } catch (SQLException e) {
////            e.printStackTrace();
////        }
////        
////        try {
////        	dao.deleteTransaction(1);
////        }catch(SQLException e) {
////        	e.printStackTrace();
////        }
//        
//       
//        try {
//        	System.out.println(dao.getBalance());
//        }catch(SQLException e) {
//        	e.printStackTrace();
//        }
//        
//        
//        try {
//
//            int month = 11;
//            int year = 2026;
//
//            BigDecimal in = dao.getMonthlyIncome(month, year);
//            BigDecimal ex = dao.getMonthlyExpense(month, year);
//            BigDecimal savings = dao.getMonthlySavings(month, year);
//
//            System.out.println("\n----- MONTHLY SUMMARY -----");
//            System.out.println("Month: " + month + "/" + year);
//            System.out.println("Total Income: ₹" + in);
//            System.out.println("Total Expense: ₹" + ex);
//            System.out.println("Monthly Savings: ₹" + savings);
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        
//        
//        Map<TransactionCategory, BigDecimal> categoryExpenses =
//                dao.getCategoryWiseExpenses(12, 2026);
//
//        System.out.println("\n===== CATEGORY-WISE EXPENSES =====");
//
//        for (Map.Entry<TransactionCategory, BigDecimal> entry
//                : categoryExpenses.entrySet()) {
//
//            System.out.println(
//                    entry.getKey() + " : ₹" + entry.getValue()
//            );
//        }
//        
//       
//
//        List<Transaction> filteredTransactions =
//                dao.getTransactionsByDateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 5));
//
//        System.out.println("\n===== DATE RANGE TRANSACTIONS =====");
//
//        for (Transaction t : filteredTransactions) {
//
//            System.out.println(
//                    t.getType() + " | " +
//                    t.getCategory() + " | ₹" +
//                    t.getAmount() + " | " +
//                    t.getDate() + " | " +
//                    t.getDescription()
//            );
//        }
//        try {
//            List<Transaction> matches = dao.searchByDescription("shop");
//            System.out.println("\n===== SEARCH RESULTS =====");
//            for (Transaction t : matches) {
//                System.out.println(
//                    t.getType() + " | " +
//                    t.getCategory() + " | ₹" +
//                    t.getAmount() + " | " +
//                    t.getDate() + " | " +
//                    t.getDescription()
//                );
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        
//        
//        try {
//            List<Transaction> foodTransactions =
//                    dao.searchByCategory(TransactionCategory.FOOD);
//
//            System.out.println("\n===== CATEGORY SEARCH: FOOD =====");
//
//            for (Transaction t : foodTransactions) {
//                System.out.println(
//                        t.getType() + " | " +
//                        t.getCategory() + " | ₹" +
//                        t.getAmount() + " | " +
//                        t.getDate() + " | " +
//                        t.getDescription()
//                );
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        
//        
//        try {
//            List<Transaction> typeResults = dao.searchByType(TransactionType.EXPENSE);
//
//            System.out.println("\n===== TYPE SEARCH: EXPENSE =====");
//            for (Transaction t : typeResults) {
//                System.out.println(
//                    t.getType() + " | " +
//                    t.getCategory() + " | ₹" +
//                    t.getAmount() + " | " +
//                    t.getDate() + " | " +
//                    t.getDescription()
//                );
//            }
//
//            typeResults = dao.searchByType(TransactionType.INCOME);
//
//            System.out.println("\n===== TYPE SEARCH: INCOME =====");
//            for (Transaction t : typeResults) {
//                System.out.println(
//                    t.getType() + " | " +
//                    t.getCategory() + " | ₹" +
//                    t.getAmount() + " | " +
//                    t.getDate() + " | " +
//                    t.getDescription()
//                );
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        
    }
    
    
    
}



