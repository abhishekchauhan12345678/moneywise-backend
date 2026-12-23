package com.moneywise.api;

import com.moneywise.TransactionDAO;
import com.moneywise.TransactionService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet("/api/balance")
public class BalanceServlet extends HttpServlet {

    private transient TransactionService transactionService;

    @Override
    public void init() {
        this.transactionService = new TransactionService(new TransactionDAO());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            BigDecimal balance = transactionService.getBalance();
            resp.getWriter().write("{\"balance\": " + balance + "}");
        } catch (SQLException e) {
        	e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\": \"Could not load balance from database\"}");
        }
    }
}