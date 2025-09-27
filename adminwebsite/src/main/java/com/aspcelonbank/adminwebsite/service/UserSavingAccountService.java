package com.aspcelonbank.adminwebsite.service;

import com.aspcelonbank.adminwebsite.entity.UserSavingAccount;
import com.aspcelonbank.adminwebsite.repository.UserSavingAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserSavingAccountService {

    private final UserSavingAccountRepository repo;

    public UserSavingAccountService(UserSavingAccountRepository repository) {
        this.repo = repository;
    }

    public UserSavingAccount create(UserSavingAccount account) {
        if (repo.existsByNationalId(account.getNationalId())) {
            throw new IllegalArgumentException("National ID already exists");
        }
        if (repo.existsByAccountNumber(account.getAccountNumber())) {
            throw new IllegalArgumentException("Account Number already exists");
        }
        if (repo.existsByUsername(account.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        return repo.save(account);
    }

    public UserSavingAccount update(Long id, UserSavingAccount updated) {
        UserSavingAccount existing = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: id=" + id));

        if (!existing.getNationalId().equals(updated.getNationalId())
                && repo.existsByNationalId(updated.getNationalId())) {
            throw new IllegalArgumentException("National ID already exists");
        }
        if (!existing.getAccountNumber().equals(updated.getAccountNumber())
                && repo.existsByAccountNumber(updated.getAccountNumber())) {
            throw new IllegalArgumentException("Account Number already exists");
        }
        if (!existing.getUsername().equals(updated.getUsername())
                && repo.existsByUsername(updated.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        existing.setFullName(updated.getFullName());
        existing.setNationalId(updated.getNationalId());
        existing.setAccountType(updated.getAccountType());
        existing.setInitialDepositAmount(updated.getInitialDepositAmount());
        existing.setAccountNumber(updated.getAccountNumber());
        existing.setUsername(updated.getUsername());
        existing.setPassword(updated.getPassword());

        return repo.save(existing);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new IllegalArgumentException("Account not found: id=" + id);
        }
        repo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Optional<UserSavingAccount> getByNationalId(String nationalId) {
        return repo.findByNationalId(nationalId);
    }

    @Transactional(readOnly = true)
    public Optional<UserSavingAccount> getByUsername(String username) {
        return repo.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public List<UserSavingAccount> getAll() {
        return repo.findAll();
    }

    // Special method: update only deposit
    public UserSavingAccount updateDeposit(String nationalId, Double newDeposit) {
        UserSavingAccount account = repo.findByNationalId(nationalId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found with National ID: " + nationalId));
        account.setInitialDepositAmount(newDeposit);
        return repo.save(account);
    }

    // New method: validate login credentials
    public UserSavingAccount validateLogin(String username, String password) {
        Optional<UserSavingAccount> accountOptional = repo.findByUsername(username);

        if (accountOptional.isEmpty()) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        UserSavingAccount account = accountOptional.get();

        if (!account.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        return account;
    }
}