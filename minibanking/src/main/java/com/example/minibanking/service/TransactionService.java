package com.example.minibanking.service;



import com.example.minibanking.entity.SavingsAccount;
import com.example.minibanking.entity.Transaction;
import com.example.minibanking.repository.SavingsAccountRepository;
import com.example.minibanking.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private SavingsAccountRepository savingsAccountRepository;

    public Transaction depositMoney(String accountNumber, BigDecimal amount,
                                    LocalDate transactionDate, String description) {

        // Validate account exists and is active
        SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));

        if (account.getStatus() != SavingsAccount.AccountStatus.ACTIVE) {
            throw new RuntimeException("Account is not active. Current status: " + account.getStatus());
        }

        // Validate transaction date
        if (transactionDate.isAfter(LocalDate.now())) {
            throw new RuntimeException("Transaction date cannot be in the future");
        }

        // Calculate new balance
        BigDecimal newBalance = account.getCurrentBalance().add(amount);

        // Create transaction record
        Transaction transaction = new Transaction(
                account,
                Transaction.TransactionType.DEPOSIT,
                amount,
                transactionDate,
                newBalance
        );
        transaction.setDescription(description != null ? description : "Deposit");

        // Update account balance
        account.setCurrentBalance(newBalance);
        savingsAccountRepository.save(account);

        // Save transaction
        return transactionRepository.save(transaction);
    }

    public Transaction withdrawMoney(String accountNumber, BigDecimal amount,
                                     LocalDate transactionDate, String description) {

        // Validate account exists and is active
        SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));

        if (account.getStatus() != SavingsAccount.AccountStatus.ACTIVE) {
            throw new RuntimeException("Account is not active. Current status: " + account.getStatus());
        }

        // Validate transaction date
        if (transactionDate.isAfter(LocalDate.now())) {
            throw new RuntimeException("Transaction date cannot be in the future");
        }

        // Validate sufficient balance
        if (account.getCurrentBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance. Current balance: Rs. " +
                    account.getCurrentBalance() + ", Withdrawal amount: Rs. " + amount);
        }

        // Calculate new balance
        BigDecimal newBalance = account.getCurrentBalance().subtract(amount);

        // Create transaction record
        Transaction transaction = new Transaction(
                account,
                Transaction.TransactionType.WITHDRAWAL,
                amount,
                transactionDate,
                newBalance
        );
        transaction.setDescription(description != null ? description : "Withdrawal");

        // Update account balance
        account.setCurrentBalance(newBalance);
        savingsAccountRepository.save(account);


        return transactionRepository.save(transaction);
    }

    public List<Transaction> getTransactionHistory(String accountNumber) {
        // Validate account exists
        SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));

        return transactionRepository.findByAccountNumberOrderByTransactionDateDescIdDesc(accountNumber);
    }

    public List<Transaction> getTransactionHistory(String accountNumber, LocalDate fromDate, LocalDate toDate) {
        // Validate account exists
        SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));

        // Validate date range
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new RuntimeException("From date cannot be after to date");
        }

        // Set default dates if not provided
        if (fromDate == null) {
            fromDate = LocalDate.of(2020, 1, 1); // Default start date
        }
        if (toDate == null) {
            toDate = LocalDate.now(); // Default end date
        }

        return transactionRepository.findByAccountNumberAndDateRange(accountNumber, fromDate, toDate);
    }

    public long getTransactionCount(String accountNumber) {
        SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));

        return transactionRepository.countByAccountId(account.getId());
    }

    public BigDecimal getCurrentBalance(String accountNumber) {
        SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));

        return account.getCurrentBalance();
    }
}