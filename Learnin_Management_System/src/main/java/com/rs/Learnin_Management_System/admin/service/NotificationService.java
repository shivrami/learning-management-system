package com.rs.Learnin_Management_System.admin.service;

import com.rs.Learnin_Management_System.admin.dto.BulkNotificationRequestDTO;
import com.rs.Learnin_Management_System.admin.dto.NotificationRequestDTO;
import com.rs.Learnin_Management_System.admin.dto.NotificationResponseDTO;

import com.rs.Learnin_Management_System.admin.entity.Notification;

import java.util.List;

public interface NotificationService {
    
    NotificationResponseDTO sendNotification(NotificationRequestDTO requestDTO);
    
    List<NotificationResponseDTO> sendBulkNotificationByRole(BulkNotificationRequestDTO requestDTO);
    
    List<NotificationResponseDTO> getNotificationsByUser(Long userId);
    
    List<NotificationResponseDTO> getUnreadNotificationsByUser(Long userId);
    
    List<NotificationResponseDTO> getNotificationsBySender(Long senderId);
    
    NotificationResponseDTO markAsRead(Long notificationId, Long userId);
    
    int markAllAsRead(Long userId);
    
    long getUnreadCount(Long userId);
    
    NotificationResponseDTO getNotificationById(Long notificationId);
    
    boolean deleteNotification(Long notificationId, Long userId);
    
    List<NotificationResponseDTO> getNotificationsByUserWithFilter(Long userId, Boolean isRead);

}