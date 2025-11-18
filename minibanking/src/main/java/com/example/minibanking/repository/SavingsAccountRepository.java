package com.example.minibanking.repository;



import com.example.minibanking.entity.SavingsAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavingsAccountRepository extends JpaRepository<SavingsAccount, Long> {

    Optional<SavingsAccount> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);

    List<SavingsAccount> findByCustomerId(Long customerId);

    @Query("SELECT s FROM SavingsAccount s WHERE s.customer.id = :customerId AND s.status = 'ACTIVE'")
    List<SavingsAccount> findActiveAccountsByCustomerId(@Param("customerId") Long customerId);

    @Query("SELECT s FROM SavingsAccount s WHERE " +
            "LOWER(s.customer.fullName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(s.accountNumber) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<SavingsAccount> findByCustomerNameOrAccountNumber(@Param("search") String search);

    @Query("SELECT COUNT(s) FROM SavingsAccount s WHERE s.customer.id = :customerId")
    long countByCustomerId(@Param("customerId") Long customerId);
}