package com.example.minibanking.controller;


import com.example.minibanking.dto.AccountDetailsResponse;
import com.example.minibanking.dto.CreateAccountRequest;
import com.example.minibanking.entity.SavingsAccount;
import com.example.minibanking.service.SavingsAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin(origins = "http://localhost:3000")
public class SavingsAccountController {

    @Autowired
    private SavingsAccountService savingsAccountService;

    // Check authentication for all account
    private boolean isAuthenticated(HttpSession session) {
        Boolean authenticated = (Boolean) session.getAttribute("authenticated");
        return authenticated != null && authenticated;
    }

    @GetMapping
    public ResponseEntity<?> getAllAccounts(
            @RequestParam(required = false) String search,
            HttpSession session) {

        if (!isAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication required"));
        }

        try {
            List<SavingsAccount> accounts;
            if (search != null && !search.trim().isEmpty()) {
                accounts = savingsAccountService.searchAccounts(search);
            } else {
                accounts = savingsAccountService.getAllAccounts();
            }

            List<AccountDetailsResponse> accountDetails = accounts.stream()
                    .map(AccountDetailsResponse::new)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", accountDetails
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAccountById(@PathVariable Long id, HttpSession session) {
        if (!isAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication required"));
        }

        try {
            SavingsAccount account = savingsAccountService.getAccountById(id)
                    .orElseThrow(() -> new RuntimeException("Account not found"));

            AccountDetailsResponse accountDetails = new AccountDetailsResponse(account);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", accountDetails
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/by-account-number/{accountNumber}")
    public ResponseEntity<?> getAccountByAccountNumber(
            @PathVariable String accountNumber,
            HttpSession session) {

        if (!isAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication required"));
        }

        try {
            SavingsAccount account = savingsAccountService.getAccountByAccountNumber(accountNumber)
                    .orElseThrow(() -> new RuntimeException("Account not found with account number: " + accountNumber));

            AccountDetailsResponse accountDetails = new AccountDetailsResponse(account);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", accountDetails
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<?> getAccountsByCustomer(
            @PathVariable Long customerId,
            HttpSession session) {

        if (!isAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication required"));
        }

        try {
            List<SavingsAccount> accounts = savingsAccountService.getAccountsByCustomerId(customerId);

            List<AccountDetailsResponse> accountDetails = accounts.stream()
                    .map(AccountDetailsResponse::new)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", accountDetails,
                    "count", accounts.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/open")
    public ResponseEntity<?> openNewAccount(
            @Valid @RequestBody CreateAccountRequest request,
            BindingResult bindingResult,
            HttpSession session) {

        if (!isAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication required"));
        }

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error ->
                    errors.put(error.getField(), error.getDefaultMessage())
            );
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "Validation failed", "errors", errors));
        }

        try {
            SavingsAccount account = savingsAccountService.openNewAccount(
                    request.getCustomerId(),
                    request.getOpeningDate(),
                    request.getInitialDeposit()
            );

            AccountDetailsResponse accountDetails = new AccountDetailsResponse(account);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "success", true,
                            "message", "Savings account opened successfully",
                            "data", accountDetails
                    ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateAccountStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusRequest,
            HttpSession session) {

        if (!isAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication required"));
        }

        try {
            String statusStr = statusRequest.get("status");
            SavingsAccount.AccountStatus status = SavingsAccount.AccountStatus.valueOf(statusStr.toUpperCase());

            SavingsAccount account = savingsAccountService.updateAccountStatus(id, status);
            AccountDetailsResponse accountDetails = new AccountDetailsResponse(account);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Account status updated successfully",
                    "data", accountDetails
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "Invalid status value"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAccount(@PathVariable Long id, HttpSession session) {
        if (!isAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication required"));
        }

        try {
            savingsAccountService.deleteAccount(id);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Account deleted successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}