package com.aspcelonbank.adminwebsite.repository;

import com.aspcelonbank.adminwebsite.entity.UserSavingAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserSavingAccountRepository extends JpaRepository<UserSavingAccount, Long> {
    Optional<UserSavingAccount> findByNationalId(String nationalId);
    Optional<UserSavingAccount> findByUsername(String username); // Added this method
    boolean existsByNationalId(String nationalId);
    boolean existsByAccountNumber(String accountNumber);
    boolean existsByUsername(String username);
}