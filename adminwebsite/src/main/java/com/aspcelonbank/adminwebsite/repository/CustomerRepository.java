package com.aspcelonbank.adminwebsite.repository;

import com.aspcelonbank.adminwebsite.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByNationalId(String nationalId);
    boolean existsByNationalId(String nationalId);
    boolean existsByEmail(String email);
}
