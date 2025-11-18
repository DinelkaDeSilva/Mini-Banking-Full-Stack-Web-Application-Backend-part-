package com.example.minibanking.dto;


import com.example.minibanking.entity.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionResponse {

    private Long id;
    private String accountNumber;
    private String transactionType;
    private BigDecimal amount;
    private LocalDate transactionDate;
    private BigDecimal balanceAfterTransaction;
    private String description;

    // Constructor from Transaction entity
    public TransactionResponse(Transaction transaction) {
        this.id = transaction.getId();
        this.accountNumber = transaction.getAccount().getAccountNumber();
        this.transactionType = transaction.getTransactionType().toString();
        this.amount = transaction.getAmount();
        this.transactionDate = transaction.getTransactionDate();
        this.balanceAfterTransaction = transaction.getBalanceAfterTransaction();
        this.description = transaction.getDescription();
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDate getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }

    public BigDecimal getBalanceAfterTransaction() { return balanceAfterTransaction; }
    public void setBalanceAfterTransaction(BigDecimal balanceAfterTransaction) {
        this.balanceAfterTransaction = balanceAfterTransaction;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}