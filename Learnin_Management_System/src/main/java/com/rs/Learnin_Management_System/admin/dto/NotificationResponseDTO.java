package com.rs.Learnin_Management_System.admin.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationResponseDTO {
    private Long id;
    private String message;
    private String timestamp;
    private boolean isRead;
    private Long senderId;
    private String senderName;
    private Long receiverId;
    private String receiverName;
}