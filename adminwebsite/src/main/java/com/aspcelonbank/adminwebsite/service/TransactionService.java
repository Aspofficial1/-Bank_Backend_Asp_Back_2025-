package com.aspcelonbank.adminwebsite.service;

import com.aspcelonbank.adminwebsite.entity.Transaction;
import com.aspcelonbank.adminwebsite.repository.TransactionRepository;
import com.aspcelonbank.adminwebsite.controller.TransactionController.TransactionSummary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository repo;

    public TransactionService(TransactionRepository repo) {
        this.repo = repo;
    }

    public Transaction create(Transaction transaction) {
        return repo.save(transaction);
    }

    public List<Transaction> getAll() {
        return repo.findAll();
    }

    public Optional<Transaction> getById(Long id) {
        return repo.findById(id);
    }

    public List<Transaction> getByAccountNumber(String accountNumber) {
        return repo.findByAccountNumber(accountNumber);
    }

    public List<Transaction> getByNationalId(String nationalId) {
        return repo.findByNationalId(nationalId);
    }

    public List<Transaction> getByTransactionType(String transactionType) {
        return repo.findByTransactionType(transactionType);
    }

    public List<Transaction> getByStatus(String status) {
        return repo.findByStatus(status);
    }

    public List<Transaction> getByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return repo.findByTransactionDateBetween(startDate, endDate);
    }

    public List<Transaction> getByAccountNumberAndDateRange(String accountNumber,
                                                            LocalDateTime startDate,
                                                            LocalDateTime endDate) {
        return repo.findByAccountNumberAndTransactionDateBetween(accountNumber, startDate, endDate);
    }

    public List<Transaction> getByAccountNumberAndTransactionType(String accountNumber, String transactionType) {
        return repo.findByAccountNumberAndTransactionType(accountNumber, transactionType);
    }

    public List<Transaction> searchTransactions(String accountNumber, String nationalId,
                                                String transactionType, String status,
                                                LocalDateTime startDate, LocalDateTime endDate) {
        // Get all transactions and filter in memory (for simplicity)
        // In production, you'd use a Criteria API or QueryDSL for dynamic queries
        List<Transaction> transactions = repo.findAll();

        return transactions.stream()
                .filter(t -> accountNumber == null || t.getAccountNumber().equals(accountNumber))
                .filter(t -> nationalId == null || t.getNationalId().equals(nationalId))
                .filter(t -> transactionType == null || t.getTransactionType().equals(transactionType))
                .filter(t -> status == null || t.getStatus().equals(status))
                .filter(t -> startDate == null || !t.getTransactionDate().isBefore(startDate))
                .filter(t -> endDate == null || !t.getTransactionDate().isAfter(endDate))
                .toList();
    }

    public TransactionSummary getAccountSummary(String accountNumber) {
        List<Transaction> transactions = repo.findByAccountNumber(accountNumber);

        double totalDeposits = transactions.stream()
                .filter(t -> Transaction.TYPE_DEPOSIT.equals(t.getTransactionType()) && Transaction.STATUS_SUCCESS.equals(t.getStatus()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalWithdrawals = transactions.stream()
                .filter(t -> Transaction.TYPE_WITHDRAWAL.equals(t.getTransactionType()) && Transaction.STATUS_SUCCESS.equals(t.getStatus()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalTransfersOut = transactions.stream()
                .filter(t -> Transaction.TYPE_TRANSFER_OUT.equals(t.getTransactionType()) && Transaction.STATUS_SUCCESS.equals(t.getStatus()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalTransfersIn = transactions.stream()
                .filter(t -> Transaction.TYPE_TRANSFER_IN.equals(t.getTransactionType()) && Transaction.STATUS_SUCCESS.equals(t.getStatus()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalLoans = transactions.stream()
                .filter(t -> Transaction.TYPE_LOAN.equals(t.getTransactionType()) && Transaction.STATUS_SUCCESS.equals(t.getStatus()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        // Calculate current balance from the latest successful transaction
        double currentBalance = transactions.stream()
                .filter(t -> Transaction.STATUS_SUCCESS.equals(t.getStatus()))
                .reduce((first, second) -> second)
                .map(Transaction::getBalanceAfter)
                .orElse(0.0);

        return new TransactionSummary(
                totalDeposits, totalWithdrawals, totalTransfersOut,
                totalTransfersIn, totalLoans, transactions.size(), currentBalance
        );
    }

    public List<Transaction> getRecentTransactions(String accountNumber, int limit) {
        return repo.findTopByAccountNumberOrderByTransactionDateDesc(accountNumber, limit);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}