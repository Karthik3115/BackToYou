package com.smartlostfound.service;

import com.smartlostfound.dto.response.NotificationDto;
import com.smartlostfound.dto.response.PageResponse;
import com.smartlostfound.entity.Notification;
import com.smartlostfound.entity.User;
import com.smartlostfound.exception.ForbiddenException;
import com.smartlostfound.exception.ResourceNotFoundException;
import com.smartlostfound.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailNotificationService emailNotificationService;

    public NotificationService(NotificationRepository notificationRepository,
                               EmailNotificationService emailNotificationService) {
        this.notificationRepository = notificationRepository;
        this.emailNotificationService = emailNotificationService;
    }

    @Transactional
    public void notifyUser(User user, String title, String message, String type, String referenceId) {
        if (user == null) {
            return;
        }
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setReferenceId(referenceId);
        notification.setRead(false);
        notificationRepository.save(notification);

        emailNotificationService.sendEmail(user.getEmail(), title, message);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getUserNotifications(Long userId, int page, int size) {
        Page<NotificationDto> notifications = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size))
                .map(NotificationDto::from);
        long unreadCount = notificationRepository.countByUserIdAndIsReadFalse(userId);

        Map<String, Object> payload = new HashMap<>();
        payload.put("notifications", PageResponse.from(notifications));
        payload.put("unreadCount", unreadCount);
        return payload;
    }

    @Transactional
    public NotificationDto markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You cannot modify another user's notification");
        }
        notification.setRead(true);
        return NotificationDto.from(notificationRepository.save(notification));
    }

    @Transactional
    public int markAllAsRead(Long userId) {
        return notificationRepository.markAllReadByUserId(userId);
    }
}
