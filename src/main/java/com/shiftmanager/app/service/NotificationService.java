package com.shiftmanager.app.service;

import com.shiftmanager.app.model.Notification;
import com.shiftmanager.app.model.User;
import com.shiftmanager.app.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public List<Notification> getUnreadNotificationsForUser(User employee) {
        return notificationRepository.findByEmployeeAndIsReadFalse(employee);
    }

    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElseThrow();
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    // NEW: Method to generate alerts when a shift is assigned
    public void createNotification(User employee, String message) {
        Notification notification = new Notification();
        notification.setEmployee(employee);
        notification.setMessage(message);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRead(false); 
        notificationRepository.save(notification);
    }
}