package com.example.minibanking.dto;


import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateAccountRequest {

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Opening date is required")
    private LocalDate openingDate;

    @NotNull(message = "Initial deposit is required")
    @DecimalMin(value = "100.00", message = "Minimum initial deposit is Rs. 100.00")
    private BigDecimal initialDeposit;


    public CreateAccountRequest() {}

    public CreateAccountRequest(Long customerId, LocalDate openingDate, BigDecimal initialDeposit) {
        this.customerId = customerId;
        this.openingDate = openingDate;
        this.initialDeposit = initialDeposit;
    }


    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public LocalDate getOpeningDate() { return openingDate; }
    public void setOpeningDate(LocalDate openingDate) { this.openingDate = openingDate; }

    public BigDecimal getInitialDeposit() { return initialDeposit; }
    public void setInitialDeposit(BigDecimal initialDeposit) { this.initialDeposit = initialDeposit; }
}