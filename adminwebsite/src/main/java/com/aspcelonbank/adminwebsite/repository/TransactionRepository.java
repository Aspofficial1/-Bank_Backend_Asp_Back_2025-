package com.aspcelonbank.adminwebsite.repository;

import com.aspcelonbank.adminwebsite.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountNumber(String accountNumber);
    List<Transaction> findByNationalId(String nationalId);
    List<Transaction> findByTransactionType(String transactionType);
    List<Transaction> findByStatus(String status);

    @Query("SELECT t FROM Transaction t WHERE t.transactionDate BETWEEN :startDate AND :endDate")
    List<Transaction> findByTransactionDateBetween(@Param("startDate") LocalDateTime startDate,
                                                   @Param("endDate") LocalDateTime endDate);

    List<Transaction> findByAccountNumberAndTransactionDateBetween(String accountNumber,
                                                                   LocalDateTime startDate,
                                                                   LocalDateTime endDate);

    // New method: Find by account number and transaction type
    List<Transaction> findByAccountNumberAndTransactionType(String accountNumber, String transactionType);

    // New method: Find recent transactions for an account with limit
    @Query(value = "SELECT * FROM transactions WHERE account_number = :accountNumber ORDER BY transaction_date DESC LIMIT :limit",
            nativeQuery = true)
    List<Transaction> findTopByAccountNumberOrderByTransactionDateDesc(@Param("accountNumber") String accountNumber,
                                                                       @Param("limit") int limit);

    // Additional useful methods
    List<Transaction> findByAccountNumberAndStatus(String accountNumber, String status);

    List<Transaction> findByTransactionTypeAndStatus(String transactionType, String status);

    @Query("SELECT t FROM Transaction t WHERE t.accountNumber = :accountNumber AND t.transactionType = :transactionType AND t.status = :status")
    List<Transaction> findByAccountNumberAndTransactionTypeAndStatus(
            @Param("accountNumber") String accountNumber,
            @Param("transactionType") String transactionType,
            @Param("status") String status);

    @Query("SELECT t FROM Transaction t WHERE t.transactionDate BETWEEN :startDate AND :endDate AND t.transactionType = :transactionType")
    List<Transaction> findByTransactionDateBetweenAndTransactionType(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("transactionType") String transactionType);

    @Query("SELECT t FROM Transaction t WHERE t.accountNumber = :accountNumber AND t.transactionDate BETWEEN :startDate AND :endDate AND t.transactionType = :transactionType")
    List<Transaction> findByAccountNumberAndTransactionDateBetweenAndTransactionType(
            @Param("accountNumber") String accountNumber,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("transactionType") String transactionType);

    // Method to find transactions with amount greater than specified
    @Query("SELECT t FROM Transaction t WHERE t.amount > :minAmount")
    List<Transaction> findByAmountGreaterThan(@Param("minAmount") Double minAmount);

    @Query("SELECT t FROM Transaction t WHERE t.accountNumber = :accountNumber AND t.amount > :minAmount")
    List<Transaction> findByAccountNumberAndAmountGreaterThan(
            @Param("accountNumber") String accountNumber,
            @Param("minAmount") Double minAmount);

    // Method to get total count of transactions for an account
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.accountNumber = :accountNumber")
    Long countByAccountNumber(@Param("accountNumber") String accountNumber);

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.accountNumber = :accountNumber AND t.transactionType = :transactionType")
    Long countByAccountNumberAndTransactionType(
            @Param("accountNumber") String accountNumber,
            @Param("transactionType") String transactionType);

    // Method to get sum of amounts for specific criteria
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.accountNumber = :accountNumber AND t.transactionType = :transactionType AND t.status = :status")
    Double sumAmountByAccountNumberAndTransactionTypeAndStatus(
            @Param("accountNumber") String accountNumber,
            @Param("transactionType") String transactionType,
            @Param("status") String status);
}