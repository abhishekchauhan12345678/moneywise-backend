package com.moneywise.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.moneywise.TransactionDAO;
import com.moneywise.TransactionService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

@WebServlet("/api/transactions/by-date")
public class DateRangeServlet extends HttpServlet {
    private final TransactionService service = new TransactionService(new TransactionDAO());
    private final ObjectMapper mapper = createMapper();

    private static ObjectMapper createMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return objectMapper;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            String startParam = req.getParameter("startDate");
            String endParam = req.getParameter("endDate");
            if (startParam == null || endParam == null) {
                throw new IllegalArgumentException("startDate and endDate are required.");
            }

            LocalDate startDate = LocalDate.parse(startParam);
            LocalDate endDate = LocalDate.parse(endParam);
            mapper.writeValue(resp.getWriter(), service.getTransactionsByDateRange(startDate, endDate));
        } catch (DateTimeParseException | IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getWriter(), Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(resp.getWriter(), Map.of("error", e.getMessage()));
        }
    }
}