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
@RequestMapping("/api/transfer")
@CrossOrigin(origins = "*")
public class TransferController {

    private final UserSavingAccountService userSavingAccountService;
    private final TransactionService transactionService;

    public TransferController(UserSavingAccountService userSavingAccountService,
                              TransactionService transactionService) {
        this.userSavingAccountService = userSavingAccountService;
        this.transactionService = transactionService;
    }

    @PostMapping("/process")
    public ResponseEntity<?> processTransfer(
            @RequestBody TransferRequest request) {

        try {
            // Validate required fields
            if (request.getSenderUserName() == null || request.getSenderUserName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("Sender username is required"));
            }

            if (request.getSenderNic() == null || request.getSenderNic().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("Sender National ID is required"));
            }

            if (request.getReceiverUserName() == null || request.getReceiverUserName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("Receiver username is required"));
            }

            if (request.getReceiverNic() == null || request.getReceiverNic().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("Receiver National ID is required"));
            }

            if (request.getAmount() == null || request.getAmount() <= 0) {
                return ResponseEntity.badRequest().body(createErrorResponse("Valid transfer amount is required"));
            }

            // Find sender by username
            Optional<UserSavingAccount> senderOptional = userSavingAccountService.getByUsername(request.getSenderUserName().trim());
            if (senderOptional.isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("Sender not found with the provided username"));
            }

            // Find receiver by username
            Optional<UserSavingAccount> receiverOptional = userSavingAccountService.getByUsername(request.getReceiverUserName().trim());
            if (receiverOptional.isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("Receiver not found with the provided username"));
            }

            UserSavingAccount sender = senderOptional.get();
            UserSavingAccount receiver = receiverOptional.get();

            // Verify sender National ID matches
            if (!sender.getNationalId().equalsIgnoreCase(request.getSenderNic().trim())) {
                return ResponseEntity.badRequest().body(createErrorResponse("Sender National ID does not match the username"));
            }

            // Verify receiver National ID matches
            if (!receiver.getNationalId().equalsIgnoreCase(request.getReceiverNic().trim())) {
                return ResponseEntity.badRequest().body(createErrorResponse("Receiver National ID does not match the username"));
            }

            // Check if sender has sufficient balance
            if (sender.getInitialDepositAmount() < request.getAmount()) {
                return ResponseEntity.badRequest().body(createErrorResponse("Sender has insufficient balance for transfer"));
            }

            // Calculate transfer fee (0.5% or minimum $5)
            double transferFee = Math.max(5.0, request.getAmount() * 0.005);
            double totalDeduction = request.getAmount() + transferFee;

            // Check if sender has sufficient balance including fee
            if (sender.getInitialDepositAmount() < totalDeduction) {
                return ResponseEntity.badRequest().body(createErrorResponse("Sender has insufficient balance (including transfer fee)"));
            }

            // Calculate new balances
            double senderNewBalance = sender.getInitialDepositAmount() - totalDeduction;
            double receiverNewBalance = receiver.getInitialDepositAmount() + request.getAmount();

            // Update sender and receiver balances
            UserSavingAccount updatedSender = userSavingAccountService.updateDeposit(
                    sender.getNationalId(),
                    senderNewBalance
            );

            UserSavingAccount updatedReceiver = userSavingAccountService.updateDeposit(
                    receiver.getNationalId(),
                    receiverNewBalance
            );

            // Create and save transfer transaction records
            String transactionId = generateTransactionId();

            // Sender transaction (TRANSFER_OUT)
            Transaction senderTransaction = new Transaction(
                    transactionId,
                    sender.getAccountNumber(),
                    sender.getNationalId(),
                    sender.getFullName(),
                    "TRANSFER_OUT",
                    request.getAmount(),
                    sender.getInitialDepositAmount(),
                    updatedSender.getInitialDepositAmount(),
                    "Transfer to " + receiver.getFullName() + " - Fee: $" + String.format("%.2f", transferFee),
                    "SUCCESS"
            );
            transactionService.create(senderTransaction);

            // Receiver transaction (TRANSFER_IN)
            Transaction receiverTransaction = new Transaction(
                    transactionId,
                    receiver.getAccountNumber(),
                    receiver.getNationalId(),
                    receiver.getFullName(),
                    "TRANSFER_IN",
                    request.getAmount(),
                    receiver.getInitialDepositAmount(),
                    updatedReceiver.getInitialDepositAmount(),
                    "Transfer from " + sender.getFullName(),
                    "SUCCESS"
            );
            transactionService.create(receiverTransaction);

            // Prepare success response
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Transfer processed successfully");
            response.put("transactionId", transactionId);
            response.put("senderPreviousBalance", sender.getInitialDepositAmount());
            response.put("receiverPreviousBalance", receiver.getInitialDepositAmount());
            response.put("transferAmount", request.getAmount());
            response.put("transferFee", transferFee);
            response.put("totalDeduction", totalDeduction);
            response.put("senderNewBalance", updatedSender.getInitialDepositAmount());
            response.put("receiverNewBalance", updatedReceiver.getInitialDepositAmount());
            response.put("senderAccount", sender.getAccountNumber());
            response.put("receiverAccount", receiver.getAccountNumber());
            response.put("senderName", sender.getFullName());
            response.put("receiverName", receiver.getFullName());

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
        return "TRF" + System.currentTimeMillis();
    }

    // Request DTO
    public static class TransferRequest {
        private String senderUserName;
        private String senderNic;
        private String receiverUserName;
        private String receiverNic;
        private Double amount;

        // Getters and setters
        public String getSenderUserName() { return senderUserName; }
        public void setSenderUserName(String senderUserName) { this.senderUserName = senderUserName; }

        public String getSenderNic() { return senderNic; }
        public void setSenderNic(String senderNic) { this.senderNic = senderNic; }

        public String getReceiverUserName() { return receiverUserName; }
        public void setReceiverUserName(String receiverUserName) { this.receiverUserName = receiverUserName; }

        public String getReceiverNic() { return receiverNic; }
        public void setReceiverNic(String receiverNic) { this.receiverNic = receiverNic; }

        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }
    }
}