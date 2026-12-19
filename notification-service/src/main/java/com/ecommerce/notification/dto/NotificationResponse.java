package com.ecommerce.notification.dto;

import com.ecommerce.notification.entity.NotificationChannel;
import com.ecommerce.notification.entity.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private Long id;
    private Long userId;
    private String title;
    private String message;
    private NotificationType type;
    private NotificationChannel channel;
    private String referenceId;
    private Boolean read;
    private LocalDateTime createdAt;
}
