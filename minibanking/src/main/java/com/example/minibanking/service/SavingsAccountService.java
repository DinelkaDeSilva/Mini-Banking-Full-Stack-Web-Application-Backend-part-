package com.example.minibanking.service;



import com.example.minibanking.entity.Customer;
import com.example.minibanking.entity.SavingsAccount;
import com.example.minibanking.repository.CustomerRepository;
import com.example.minibanking.repository.SavingsAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@Transactional
public class SavingsAccountService {

    @Autowired
    private SavingsAccountRepository savingsAccountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public List<SavingsAccount> getAllAccounts() {
        return savingsAccountRepository.findAll();
    }

    public Optional<SavingsAccount> getAccountById(Long id) {
        return savingsAccountRepository.findById(id);
    }

    public Optional<SavingsAccount> getAccountByAccountNumber(String accountNumber) {
        return savingsAccountRepository.findByAccountNumber(accountNumber);
    }

    public List<SavingsAccount> getAccountsByCustomerId(Long customerId) {
        return savingsAccountRepository.findByCustomerId(customerId);
    }

    public List<SavingsAccount> searchAccounts(String search) {
        if (search == null || search.trim().isEmpty()) {
            return getAllAccounts();
        }
        return savingsAccountRepository.findByCustomerNameOrAccountNumber(search.trim());
    }

    public SavingsAccount openNewAccount(Long customerId, LocalDate openingDate, BigDecimal initialDeposit) {
        // Validate customer exists
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + customerId));

        // Validate initial deposit
        if (initialDeposit == null || initialDeposit.compareTo(new BigDecimal("100.00")) < 0) {
            throw new RuntimeException("Minimum initial deposit is Rs. 100.00");
        }

        // Validate opening date
        if (openingDate == null) {
            throw new RuntimeException("Opening date is required");
        }

        if (openingDate.isAfter(LocalDate.now())) {
            throw new RuntimeException("Opening date cannot be in the future");
        }

        // Create new account
        SavingsAccount account = new SavingsAccount(customer, openingDate, initialDeposit);
        account.setAccountNumber(generateAccountNumber());

        // Ensure account number is unique
        while (savingsAccountRepository.existsByAccountNumber(account.getAccountNumber())) {
            account.setAccountNumber(generateAccountNumber());
        }

        return savingsAccountRepository.save(account);
    }

    public SavingsAccount updateAccountStatus(Long id, SavingsAccount.AccountStatus status) {
        SavingsAccount account = savingsAccountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));

        account.setStatus(status);
        return savingsAccountRepository.save(account);
    }

    public void deleteAccount(Long id) {
        SavingsAccount account = savingsAccountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));

        // Check if account has balance
        if (account.getCurrentBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new RuntimeException("Cannot delete account with remaining balance. Current balance: Rs. " +
                    account.getCurrentBalance());
        }

        savingsAccountRepository.deleteById(id);
    }

    public long getAccountCountByCustomer(Long customerId) {
        return savingsAccountRepository.countByCustomerId(customerId);
    }


    private String generateAccountNumber() {
        // Format: SA + YYYYMMDD + 4 digit random number
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Random random = new Random();
        int randomNum = 1000 + random.nextInt(9000); // 4 digit random number
        return "SA" + dateStr + randomNum;
    }
}