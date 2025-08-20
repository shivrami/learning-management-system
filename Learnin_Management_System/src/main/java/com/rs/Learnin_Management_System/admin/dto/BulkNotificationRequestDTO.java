package com.rs.Learnin_Management_System.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BulkNotificationRequestDTO {
    @NotNull(message = "Sender ID is required")
    private Long senderId;
    
    @NotBlank(message = "Receiver role is required")
    private String receiverRole;
    
    @NotBlank(message = "Message cannot be empty")
    private String message;
}