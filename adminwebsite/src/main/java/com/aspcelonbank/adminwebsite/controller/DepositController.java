package com.aspcelonbank.adminwebsite.controller;

import com.aspcelonbank.adminwebsite.entity.UserSavingAccount;
import com.aspcelonbank.adminwebsite.entity.Transaction;
import com.aspcelonbank.adminwebsite.service.UserSavingAccountService;
import com.aspcelonbank.adminwebsite.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/deposit")
@CrossOrigin(origins = "*")
public class DepositController {

    private final UserSavingAccountService userSavingAccountService;
    private final TransactionService transactionService;

    public DepositController(UserSavingAccountService userSavingAccountService,
                             TransactionService transactionService) {
        this.userSavingAccountService = userSavingAccountService;
        this.transactionService = transactionService;
    }

    @PostMapping("/validate-and-update")
    public ResponseEntity<?> validateAndUpdateDeposit(
            @RequestBody DepositRequest request) {

        try {
            // Validate required fields
            if (request.getUserName() == null || request.getUserName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("Username is required"));
            }

            if (request.getNic() == null || request.getNic().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("National ID is required"));
            }

            if (request.getAmount() == null || request.getAmount() <= 0) {
                return ResponseEntity.badRequest().body(createErrorResponse("Valid deposit amount is required"));
            }

            // Use the new service method to find user by username
            Optional<UserSavingAccount> userOptional = userSavingAccountService.getByUsername(request.getUserName().trim());

            if (userOptional.isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("User not found with the provided username"));
            }

            UserSavingAccount user = userOptional.get();

            // Verify National ID matches
            if (!user.getNationalId().equalsIgnoreCase(request.getNic().trim())) {
                return ResponseEntity.badRequest().body(createErrorResponse("National ID does not match the username"));
            }

            // Calculate new deposit amount (add to existing initial deposit)
            double newDepositAmount = user.getInitialDepositAmount() + request.getAmount();

            // Update the initial deposit amount using existing service method
            UserSavingAccount updatedUser = userSavingAccountService.updateDeposit(
                    user.getNationalId(),
                    newDepositAmount
            );

            // Create and save transaction record
            Transaction transaction = new Transaction(
                    generateTransactionId(),
                    user.getAccountNumber(),
                    user.getNationalId(),
                    user.getFullName(),
                    "DEPOSIT",
                    request.getAmount(),
                    user.getInitialDepositAmount(),
                    updatedUser.getInitialDepositAmount(),
                    "Cash deposit processed",
                    "SUCCESS"
            );
            transactionService.create(transaction);

            // Prepare success response
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Deposit processed successfully");
            response.put("transactionId", transaction.getTransactionId());
            response.put("previousBalance", user.getInitialDepositAmount());
            response.put("depositAmount", request.getAmount());
            response.put("newBalance", updatedUser.getInitialDepositAmount());
            response.put("accountNumber", user.getAccountNumber());
            response.put("customerName", user.getFullName());

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(createErrorResponse("An unexpected error occurred: " + e.getMessage()));
        }
    }

    // Helper method to create error response
    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("success", false);
        errorResponse.put("message", message);
        return errorResponse;
    }

    // Generate a unique transaction ID
    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis();
    }

    // Request DTO
    public static class DepositRequest {
        private String userName;
        private String nic;
        private Double amount;

        // Getters and setters
        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }

        public String getNic() { return nic; }
        public void setNic(String nic) { this.nic = nic; }

        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }
    }
}