package com.example.minibanking.repository;



import com.example.minibanking.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {


    List<Transaction> findByAccountIdOrderByTransactionDateDescIdDesc(Long accountId);

    // Find transactions by account ID within date range
    @Query("SELECT t FROM Transaction t WHERE t.account.id = :accountId " +
            "AND t.transactionDate >= :fromDate AND t.transactionDate <= :toDate " +
            "ORDER BY t.transactionDate DESC, t.id DESC")
    List<Transaction> findByAccountIdAndDateRange(@Param("accountId") Long accountId,
                                                  @Param("fromDate") LocalDate fromDate,
                                                  @Param("toDate") LocalDate toDate);

    // Find transactions by account number
    @Query("SELECT t FROM Transaction t WHERE t.account.accountNumber = :accountNumber " +
            "ORDER BY t.transactionDate DESC, t.id DESC")
    List<Transaction> findByAccountNumberOrderByTransactionDateDescIdDesc(@Param("accountNumber") String accountNumber);

    // Find transactions by account number within date range
    @Query("SELECT t FROM Transaction t WHERE t.account.accountNumber = :accountNumber " +
            "AND t.transactionDate >= :fromDate AND t.transactionDate <= :toDate " +
            "ORDER BY t.transactionDate DESC, t.id DESC")
    List<Transaction> findByAccountNumberAndDateRange(@Param("accountNumber") String accountNumber,
                                                      @Param("fromDate") LocalDate fromDate,
                                                      @Param("toDate") LocalDate toDate);

    // Get latest transaction for balance verification
    @Query("SELECT t FROM Transaction t WHERE t.account.id = :accountId " +
            "ORDER BY t.transactionDate DESC, t.id DESC LIMIT 1")
    Transaction findLatestTransactionByAccountId(@Param("accountId") Long accountId);

    // Count transactions account
    long countByAccountId(Long accountId);
}