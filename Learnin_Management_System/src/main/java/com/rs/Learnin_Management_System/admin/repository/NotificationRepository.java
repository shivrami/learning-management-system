package com.rs.Learnin_Management_System.admin.repository;

import com.rs.Learnin_Management_System.admin.entity.Notification;
import com.rs.Learnin_Management_System.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByReceiverOrderByTimestampDesc(User receiver);
    
    List<Notification> findByReceiverAndIsReadOrderByTimestampDesc(User receiver, boolean isRead);
    
    List<Notification> findBySenderOrderByTimestampDesc(User sender);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.receiver = :receiver AND n.isRead = false")
    long countUnreadNotificationsByReceiver(@Param("receiver") User receiver);
    
    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.receiver = :receiver AND n.isRead = false")
    int markAllAsReadForReceiver(@Param("receiver") User receiver);
    
    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.id = :notificationId AND n.receiver = :receiver")
    int markAsRead(@Param("notificationId") Long notificationId, @Param("receiver") User receiver);
    
    @Query("SELECT n FROM Notification n WHERE n.receiver = :receiver AND " +
           "(:isRead IS NULL OR n.isRead = :isRead) ORDER BY n.timestamp DESC")
    List<Notification> findByReceiverWithReadStatus(@Param("receiver") User receiver, 
                                                   @Param("isRead") Boolean isRead);
}