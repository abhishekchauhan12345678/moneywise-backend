
package com.moneywise;
import java.time.LocalDate;
import java.math.BigDecimal;
public class Transaction {

    private TransactionType type;
    private BigDecimal amount;
    private LocalDate date;
    private String description;
    private TransactionCategory category;

    public Transaction() {
    }
    public Transaction(
            TransactionType type,
            BigDecimal amount,
            LocalDate date,
            String description,
            TransactionCategory category) {

        setType(type);
        setAmount(amount);
        setDate(date);
        setDescription(description);
        setCategory(category);
    }
    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        if (type == null) {
            throw new IllegalArgumentException(
                "Transaction type cannot be null"
            );
        }

        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
        	throw new IllegalArgumentException("Argument should be greater than zero");
        	
        }
        this.amount = amount;
    }
    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException(
                "Transaction date cannot be null"
            );
        }

        this.date = date;
    }
    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Transaction description cannot be empty"
            );
        }

        this.description = description.trim();
    }
    public String getDescription() {
        return description;
    }
    public TransactionCategory getCategory() {
        return category;
    }
    public void setCategory(TransactionCategory category) {
        if (category == null) {
            throw new IllegalArgumentException(
                "Transaction category cannot be empty"
            );
        }
        

        this.category = category;

    }
}
