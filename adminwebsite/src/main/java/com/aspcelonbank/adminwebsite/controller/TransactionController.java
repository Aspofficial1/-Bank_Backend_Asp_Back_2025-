package com.aspcelonbank.adminwebsite.controller;

import com.aspcelonbank.adminwebsite.entity.Transaction;
import com.aspcelonbank.adminwebsite.service.TransactionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Transaction>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getById(@PathVariable Long id) {
        return service.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<Transaction>> getByAccountNumber(@PathVariable String accountNumber) {
        return ResponseEntity.ok(service.getByAccountNumber(accountNumber));
    }

    @GetMapping("/national-id/{nationalId}")
    public ResponseEntity<List<Transaction>> getByNationalId(@PathVariable String nationalId) {
        return ResponseEntity.ok(service.getByNationalId(nationalId));
    }

    @GetMapping("/type/{transactionType}")
    public ResponseEntity<List<Transaction>> getByTransactionType(@PathVariable String transactionType) {
        return ResponseEntity.ok(service.getByTransactionType(transactionType));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Transaction>> getByStatus(@PathVariable String status) {
        return ResponseEntity.ok(service.getByStatus(status));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<Transaction>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(service.getByDateRange(startDate, endDate));
    }

    @GetMapping("/account/{accountNumber}/date-range")
    public ResponseEntity<List<Transaction>> getByAccountNumberAndDateRange(
            @PathVariable String accountNumber,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(service.getByAccountNumberAndDateRange(accountNumber, startDate, endDate));
    }

    // New endpoints for specific transaction types
    @GetMapping("/account/{accountNumber}/deposits")
    public ResponseEntity<List<Transaction>> getDepositsByAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(service.getByAccountNumberAndTransactionType(accountNumber, Transaction.TYPE_DEPOSIT));
    }

    @GetMapping("/account/{accountNumber}/withdrawals")
    public ResponseEntity<List<Transaction>> getWithdrawalsByAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(service.getByAccountNumberAndTransactionType(accountNumber, Transaction.TYPE_WITHDRAWAL));
    }

    @GetMapping("/account/{accountNumber}/transfers-out")
    public ResponseEntity<List<Transaction>> getTransfersOutByAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(service.getByAccountNumberAndTransactionType(accountNumber, Transaction.TYPE_TRANSFER_OUT));
    }

    @GetMapping("/account/{accountNumber}/transfers-in")
    public ResponseEntity<List<Transaction>> getTransfersInByAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(service.getByAccountNumberAndTransactionType(accountNumber, Transaction.TYPE_TRANSFER_IN));
    }

    @GetMapping("/account/{accountNumber}/loans")
    public ResponseEntity<List<Transaction>> getLoansByAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(service.getByAccountNumberAndTransactionType(accountNumber, Transaction.TYPE_LOAN));
    }

    // Get transactions by multiple criteria
    @GetMapping("/search")
    public ResponseEntity<List<Transaction>> searchTransactions(
            @RequestParam(required = false) String accountNumber,
            @RequestParam(required = false) String nationalId,
            @RequestParam(required = false) String transactionType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        return ResponseEntity.ok(service.searchTransactions(accountNumber, nationalId, transactionType, status, startDate, endDate));
    }

    // Get account summary
    @GetMapping("/account/{accountNumber}/summary")
    public ResponseEntity<TransactionSummary> getAccountSummary(@PathVariable String accountNumber) {
        return ResponseEntity.ok(service.getAccountSummary(accountNumber));
    }

    // Get recent transactions
    @GetMapping("/account/{accountNumber}/recent")
    public ResponseEntity<List<Transaction>> getRecentTransactions(
            @PathVariable String accountNumber,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(service.getRecentTransactions(accountNumber, limit));
    }

    @PostMapping
    public ResponseEntity<Transaction> create(@RequestBody Transaction transaction) {
        return ResponseEntity.ok(service.create(transaction));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // DTO for account summary
    public static class TransactionSummary {
        private final double totalDeposits;
        private final double totalWithdrawals;
        private final double totalTransfersOut;
        private final double totalTransfersIn;
        private final double totalLoans;
        private final int transactionCount;
        private final double currentBalance;

        public TransactionSummary(double totalDeposits, double totalWithdrawals,
                                  double totalTransfersOut, double totalTransfersIn,
                                  double totalLoans, int transactionCount, double currentBalance) {
            this.totalDeposits = totalDeposits;
            this.totalWithdrawals = totalWithdrawals;
            this.totalTransfersOut = totalTransfersOut;
            this.totalTransfersIn = totalTransfersIn;
            this.totalLoans = totalLoans;
            this.transactionCount = transactionCount;
            this.currentBalance = currentBalance;
        }

        // Getters
        public double getTotalDeposits() { return totalDeposits; }
        public double getTotalWithdrawals() { return totalWithdrawals; }
        public double getTotalTransfersOut() { return totalTransfersOut; }
        public double getTotalTransfersIn() { return totalTransfersIn; }
        public double getTotalLoans() { return totalLoans; }
        public int getTransactionCount() { return transactionCount; }
        public double getCurrentBalance() { return currentBalance; }
        public double getNetFlow() {
            return totalDeposits + totalTransfersIn - totalWithdrawals - totalTransfersOut;
        }
    }
}