package com.rs.Learnin_Management_System.admin.controller;

import com.rs.Learnin_Management_System.admin.dto.NotificationRequestDTO;
import com.rs.Learnin_Management_System.admin.dto.NotificationResponseDTO;
import com.rs.Learnin_Management_System.admin.dto.BulkNotificationRequestDTO;
import com.rs.Learnin_Management_System.admin.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationService notificationService;

    // Send notification to specific user
    @PostMapping("/admin/notifications")
    public ResponseEntity<NotificationResponseDTO> sendNotification(@Valid @RequestBody NotificationRequestDTO requestDTO) {
        try {
            log.info("Received request to send notification from {} to {}", requestDTO.getSenderId(), requestDTO.getReceiverId());
            NotificationResponseDTO response = notificationService.sendNotification(requestDTO);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error sending notification: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/notifications/send")
    public ResponseEntity<List<NotificationResponseDTO>> sendBulkNotification(
            @RequestParam Long senderId,
            @RequestParam String receiverRole,
            @RequestParam String message) {
        try {
            log.info("Received request to send bulk notification from {} to role {}", senderId, receiverRole);
            
            BulkNotificationRequestDTO requestDTO = new BulkNotificationRequestDTO();
            requestDTO.setSenderId(senderId);
            requestDTO.setReceiverRole(receiverRole);
            requestDTO.setMessage(message);
            
            List<NotificationResponseDTO> response = notificationService.sendBulkNotificationByRole(requestDTO);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error sending bulk notification: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get all notifications for a user
    @GetMapping("/notifications/user/{userId}")
    public ResponseEntity<List<NotificationResponseDTO>> getUserNotifications(@PathVariable Long userId) {
        try {
            log.info("Received request to get notifications for user: {}", userId);
            List<NotificationResponseDTO> notifications = notificationService.getNotificationsByUser(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            log.error("Error fetching user notifications: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

 
    @GetMapping("/notifications/user/{userId}/unread")
    public ResponseEntity<List<NotificationResponseDTO>> getUnreadNotifications(@PathVariable Long userId) {
        try {
            log.info("Received request to get unread notifications for user: {}", userId);
            List<NotificationResponseDTO> notifications = notificationService.getUnreadNotificationsByUser(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            log.error("Error fetching unread notifications: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get notifications with filter
    @GetMapping("/notifications/user/{userId}/filter")
    public ResponseEntity<List<NotificationResponseDTO>> getNotificationsWithFilter(
            @PathVariable Long userId,
            @RequestParam(required = false) Boolean isRead) {
        try {
            log.info("Received request to get filtered notifications for user: {} with read status: {}", userId, isRead);
            List<NotificationResponseDTO> notifications = notificationService.getNotificationsByUserWithFilter(userId, isRead);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            log.error("Error fetching filtered notifications: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get notifications sent by a user
    @GetMapping("/notifications/sent/{senderId}")
    public ResponseEntity<List<NotificationResponseDTO>> getSentNotifications(@PathVariable Long senderId) {
        try {
            log.info("Received request to get sent notifications for user: {}", senderId);
            List<NotificationResponseDTO> notifications = notificationService.getNotificationsBySender(senderId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            log.error("Error fetching sent notifications: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


    @PutMapping("/notifications/{notificationId}/read")
    public ResponseEntity<NotificationResponseDTO> markAsRead(
            @PathVariable Long notificationId,
            @RequestParam Long userId) {
        try {
            log.info("Received request to mark notification {} as read for user: {}", notificationId, userId);
            NotificationResponseDTO response = notificationService.markAsRead(notificationId, userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error marking notification as read: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

 
    @PutMapping("/notifications/user/{userId}/read-all")
    public ResponseEntity<Map<String, Object>> markAllAsRead(@PathVariable Long userId) {
        try {
            log.info("Received request to mark all notifications as read for user: {}", userId);
            int updatedCount = notificationService.markAllAsRead(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "All notifications marked as read");
            response.put("updatedCount", updatedCount);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error marking all notifications as read: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

 
    @GetMapping("/notifications/user/{userId}/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@PathVariable Long userId) {
        try {
            log.info("Received request to get unread count for user: {}", userId);
            long count = notificationService.getUnreadCount(userId);
            
            Map<String, Long> response = new HashMap<>();
            response.put("unreadCount", count);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error fetching unread count: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


    @GetMapping("/notifications/{notificationId}")
    public ResponseEntity<NotificationResponseDTO> getNotificationById(@PathVariable Long notificationId) {
        try {
            log.info("Received request to get notification: {}", notificationId);
            NotificationResponseDTO notification = notificationService.getNotificationById(notificationId);
            return ResponseEntity.ok(notification);
        } catch (Exception e) {
            log.error("Error fetching notification: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }


    @DeleteMapping("/notifications/{notificationId}")
    public ResponseEntity<Map<String, String>> deleteNotification(
            @PathVariable Long notificationId,
            @RequestParam Long userId) {
        try {
            log.info("Received request to delete notification {} for user: {}", notificationId, userId);
            boolean deleted = notificationService.deleteNotification(notificationId, userId);
            
            Map<String, String> response = new HashMap<>();
            if (deleted) {
                response.put("message", "Notification deleted successfully");
                return ResponseEntity.ok(response);
            } else {
                response.put("message", "Notification not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (Exception e) {
            log.error("Error deleting notification: {}", e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}