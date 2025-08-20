package com.rs.Learnin_Management_System.admin.entity;

import com.rs.Learnin_Management_System.baseEntity.BaseEntity;
import com.rs.Learnin_Management_System.entity.User;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "notifications")
public class Notification extends BaseEntity {

    private String message;

    private LocalDateTime timestamp;

    private boolean isRead;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id")
    private User sender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id")
    private User receiver;
}
