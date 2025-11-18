package com.example.minibanking.dto;


import com.example.minibanking.entity.SavingsAccount;
import java.math.BigDecimal;
import java.time.LocalDate;

public class AccountDetailsResponse {

    private Long id;
    private String accountNumber;
    private String customerName;
    private String customerNic;
    private LocalDate openingDate;
    private BigDecimal initialDeposit;
    private BigDecimal currentBalance;
    private String status;

    // Constructor from SavingsAccount entity
    public AccountDetailsResponse(SavingsAccount account) {
        this.id = account.getId();
        this.accountNumber = account.getAccountNumber();
        this.customerName = account.getCustomer().getFullName();
        this.customerNic = account.getCustomer().getNicPassport();
        this.openingDate = account.getOpeningDate();
        this.initialDeposit = account.getInitialDeposit();
        this.currentBalance = account.getCurrentBalance();
        this.status = account.getStatus().toString();
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerNic() { return customerNic; }
    public void setCustomerNic(String customerNic) { this.customerNic = customerNic; }

    public LocalDate getOpeningDate() { return openingDate; }
    public void setOpeningDate(LocalDate openingDate) { this.openingDate = openingDate; }

    public BigDecimal getInitialDeposit() { return initialDeposit; }
    public void setInitialDeposit(BigDecimal initialDeposit) { this.initialDeposit = initialDeposit; }

    public BigDecimal getCurrentBalance() { return currentBalance; }
    public void setCurrentBalance(BigDecimal currentBalance) { this.currentBalance = currentBalance; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}