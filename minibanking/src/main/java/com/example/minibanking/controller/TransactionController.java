package com.example.minibanking.controller;


import com.example.minibanking.dto.*;
import com.example.minibanking.entity.Transaction;
import com.example.minibanking.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "http://localhost:3000")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    // Check authentication for all transaction operations
    private boolean isAuthenticated(HttpSession session) {
        Boolean authenticated = (Boolean) session.getAttribute("authenticated");
        return authenticated != null && authenticated;
    }

    @PostMapping("/deposit")
    public ResponseEntity<?> depositMoney(
            @Valid @RequestBody DepositRequest request,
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
            Transaction transaction = transactionService.depositMoney(
                    request.getAccountNumber(),
                    request.getAmount(),
                    request.getTransactionDate(),
                    request.getDescription()
            );

            TransactionResponse response = new TransactionResponse(transaction);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "success", true,
                            "message", "Deposit successful",
                            "data", response
                    ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdrawMoney(
            @Valid @RequestBody WithdrawalRequest request,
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
            Transaction transaction = transactionService.withdrawMoney(
                    request.getAccountNumber(),
                    request.getAmount(),
                    request.getTransactionDate(),
                    request.getDescription()
            );

            TransactionResponse response = new TransactionResponse(transaction);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "success", true,
                            "message", "Withdrawal successful",
                            "data", response
                    ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/history/{accountNumber}")
    public ResponseEntity<?> getTransactionHistory(
            @PathVariable String accountNumber,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            HttpSession session) {

        if (!isAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication required"));
        }

        try {
            List<Transaction> transactions;

            if (fromDate != null || toDate != null) {
                transactions = transactionService.getTransactionHistory(accountNumber, fromDate, toDate);
            } else {
                transactions = transactionService.getTransactionHistory(accountNumber);
            }

            List<TransactionResponse> transactionResponses = transactions.stream()
                    .map(TransactionResponse::new)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", transactionResponses,
                    "count", transactions.size(),
                    "accountNumber", accountNumber,
                    "fromDate", fromDate != null ? fromDate.toString() : "All",
                    "toDate", toDate != null ? toDate.toString() : "All"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/history")
    public ResponseEntity<?> getTransactionHistoryByRequest(
            @Valid @RequestBody TransactionHistoryRequest request,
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
            List<Transaction> transactions = transactionService.getTransactionHistory(
                    request.getAccountNumber(),
                    request.getFromDate(),
                    request.getToDate()
            );

            List<TransactionResponse> transactionResponses = transactions.stream()
                    .map(TransactionResponse::new)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", transactionResponses,
                    "count", transactions.size(),
                    "accountNumber", request.getAccountNumber(),
                    "fromDate", request.getFromDate() != null ? request.getFromDate().toString() : "All",
                    "toDate", request.getToDate() != null ? request.getToDate().toString() : "All"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/balance/{accountNumber}")
    public ResponseEntity<?> getCurrentBalance(
            @PathVariable String accountNumber,
            HttpSession session) {

        if (!isAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication required"));
        }

        try {
            var currentBalance = transactionService.getCurrentBalance(accountNumber);
            var transactionCount = transactionService.getTransactionCount(accountNumber);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "accountNumber", accountNumber,
                    "currentBalance", currentBalance,
                    "transactionCount", transactionCount
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}