package com.rs.Learnin_Management_System.admin.serviceimpl;


import com.rs.Learnin_Management_System.admin.dto.BulkNotificationRequestDTO;
import com.rs.Learnin_Management_System.admin.dto.NotificationRequestDTO;
import com.rs.Learnin_Management_System.admin.dto.NotificationResponseDTO;

import com.rs.Learnin_Management_System.admin.entity.Notification;
import com.rs.Learnin_Management_System.admin.repository.NotificationRepository;
import com.rs.Learnin_Management_System.admin.service.NotificationService;
import com.rs.Learnin_Management_System.entity.Role;
import com.rs.Learnin_Management_System.entity.User;

import com.rs.Learnin_Management_System.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    @Override
    public NotificationResponseDTO sendNotification(NotificationRequestDTO requestDTO) {
        log.info("Sending notification from user {} to user {}", requestDTO.getSenderId(), requestDTO.getReceiverId());
        
        User sender = userRepository.findById(requestDTO.getSenderId())
                .orElseThrow(() -> new RuntimeException("Sender not found with id: " + requestDTO.getSenderId()));
        
        User receiver = userRepository.findById(requestDTO.getReceiverId())
                .orElseThrow(() -> new RuntimeException("Receiver not found with id: " + requestDTO.getReceiverId()));
        
        Notification notification = new Notification();
        notification.setSender(sender);
        notification.setReceiver(receiver);
        notification.setMessage(requestDTO.getMessage());
        notification.setTimestamp(LocalDateTime.now());
        notification.setRead(false);
        
        Notification savedNotification = notificationRepository.save(notification);
        log.info("Notification sent successfully with id: {}", savedNotification.getId());
        
        return convertToResponseDTO(savedNotification);
    }

    @Override
    public List<NotificationResponseDTO> sendBulkNotificationByRole(BulkNotificationRequestDTO requestDTO) {
        log.info("Sending bulk notification from user {} to role {}", requestDTO.getSenderId(), requestDTO.getReceiverRole());
        
        User sender = userRepository.findById(requestDTO.getSenderId())
                .orElseThrow(() -> new RuntimeException("Sender not found with id: " + requestDTO.getSenderId()));
        
        Role role;
        try {
            role = Role.valueOf(requestDTO.getReceiverRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid role: " + requestDTO.getReceiverRole());
        }
        
        List<User> receivers = userRepository.findByRole(role);
        if (receivers.isEmpty()) {
            log.warn("No users found with role: {}", role);
            return new ArrayList<>();
        }
        
        List<Notification> notifications = new ArrayList<>();
        LocalDateTime timestamp = LocalDateTime.now();
        
        for (User receiver : receivers) {
            Notification notification = new Notification();
            notification.setSender(sender);
            notification.setReceiver(receiver);
            notification.setMessage(requestDTO.getMessage());
            notification.setTimestamp(timestamp);
            notification.setRead(false);
            notifications.add(notification);
        }
        
        List<Notification> savedNotifications = notificationRepository.saveAll(notifications);
        log.info("Bulk notification sent to {} users with role {}", savedNotifications.size(), role);
        
        return savedNotifications.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponseDTO> getNotificationsByUser(Long userId) {
        log.info("Fetching notifications for user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        List<Notification> notifications = notificationRepository.findByReceiverOrderByTimestampDesc(user);
        
        return notifications.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponseDTO> getUnreadNotificationsByUser(Long userId) {
        log.info("Fetching unread notifications for user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        List<Notification> notifications = notificationRepository.findByReceiverAndIsReadOrderByTimestampDesc(user, false);
        
        return notifications.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponseDTO> getNotificationsBySender(Long senderId) {
        log.info("Fetching notifications sent by user: {}", senderId);
        
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Sender not found with id: " + senderId));
        
        List<Notification> notifications = notificationRepository.findBySenderOrderByTimestampDesc(sender);
        
        return notifications.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public NotificationResponseDTO markAsRead(Long notificationId, Long userId) {
        log.info("Marking notification {} as read for user: {}", notificationId, userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + notificationId));
        
        if (!notification.getReceiver().getId().equals(userId)) {
            throw new RuntimeException("User not authorized to mark this notification as read");
        }
        
        notification.setRead(true);
        Notification savedNotification = notificationRepository.save(notification);
        
        return convertToResponseDTO(savedNotification);
    }

    @Override
    public int markAllAsRead(Long userId) {
        log.info("Marking all notifications as read for user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        return notificationRepository.markAllAsReadForReceiver(user);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        return notificationRepository.countUnreadNotificationsByReceiver(user);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationResponseDTO getNotificationById(Long notificationId) {
        log.info("Fetching notification with id: {}", notificationId);
        
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + notificationId));
        
        return convertToResponseDTO(notification);
    }

    @Override
    public boolean deleteNotification(Long notificationId, Long userId) {
        log.info("Deleting notification {} for user: {}", notificationId, userId);
        
        Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
        if (notificationOpt.isEmpty()) {
            return false;
        }
        
        Notification notification = notificationOpt.get();
        if (!notification.getReceiver().getId().equals(userId)) {
            throw new RuntimeException("User not authorized to delete this notification");
        }
        
        notificationRepository.delete(notification);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponseDTO> getNotificationsByUserWithFilter(Long userId, Boolean isRead) {
        log.info("Fetching notifications for user {} with read filter: {}", userId, isRead);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        List<Notification> notifications = notificationRepository.findByReceiverWithReadStatus(user, isRead);
        
        return notifications.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    private NotificationResponseDTO convertToResponseDTO(Notification notification) {
        NotificationResponseDTO dto = new NotificationResponseDTO();
        dto.setId(notification.getId());
        dto.setMessage(notification.getMessage());
        dto.setTimestamp(notification.getTimestamp().format(FORMATTER));
        dto.setRead(notification.isRead());
        dto.setSenderId(notification.getSender().getId());
        dto.setSenderName(notification.getSender().getFullname());
        dto.setReceiverId(notification.getReceiver().getId());
        dto.setReceiverName(notification.getReceiver().getFullname());
        return dto;
    }
}