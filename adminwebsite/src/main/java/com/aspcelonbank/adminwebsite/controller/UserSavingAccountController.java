package com.aspcelonbank.adminwebsite.controller;

import com.aspcelonbank.adminwebsite.entity.UserSavingAccount;
import com.aspcelonbank.adminwebsite.service.UserSavingAccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/saving-accounts")
@CrossOrigin(origins = "*")
public class UserSavingAccountController {

    private final UserSavingAccountService service;

    public UserSavingAccountController(UserSavingAccountService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<UserSavingAccount> create(@RequestBody UserSavingAccount account) {
        return ResponseEntity.ok(service.create(account));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserSavingAccount> update(@PathVariable Long id, @RequestBody UserSavingAccount account) {
        return ResponseEntity.ok(service.update(id, account));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search/{nationalId}")
    public ResponseEntity<UserSavingAccount> getByNationalId(@PathVariable String nationalId) {
        return service.getByNationalId(nationalId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<UserSavingAccount>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PatchMapping("/deposit/{nationalId}")
    public ResponseEntity<UserSavingAccount> updateDeposit(@PathVariable String nationalId,
                                                           @RequestParam Double amount) {
        return ResponseEntity.ok(service.updateDeposit(nationalId, amount));
    }

    // New login endpoint
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            UserSavingAccount account = service.validateLogin(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
            );

            // Create response without password for security
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Login successful");
            response.put("account", createAccountResponse(account));

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    // Helper method to create account response without sensitive data
    private Map<String, Object> createAccountResponse(UserSavingAccount account) {
        Map<String, Object> accountResponse = new HashMap<>();
        accountResponse.put("id", account.getId());
        accountResponse.put("fullName", account.getFullName());
        accountResponse.put("nationalId", account.getNationalId());
        accountResponse.put("accountType", account.getAccountType());
        accountResponse.put("initialDepositAmount", account.getInitialDepositAmount());
        accountResponse.put("accountNumber", account.getAccountNumber());
        accountResponse.put("username", account.getUsername());
        // Note: We don't include the password in the response
        return accountResponse;
    }

    // Login request DTO
    public static class LoginRequest {
        private String username;
        private String password;

        // Getters and setters
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}