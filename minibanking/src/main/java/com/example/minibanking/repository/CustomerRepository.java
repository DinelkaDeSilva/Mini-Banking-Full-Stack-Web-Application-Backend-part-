package com.example.minibanking.repository;



import com.example.minibanking.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("SELECT c FROM Customer c WHERE " +
            "LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.nicPassport) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Customer> findByFullNameOrNicPassportContainingIgnoreCase(@Param("search") String search);

    Optional<Customer> findByNicPassport(String nicPassport);
    boolean existsByNicPassport(String nicPassport);
    boolean existsByEmailAddress(String emailAddress);
}