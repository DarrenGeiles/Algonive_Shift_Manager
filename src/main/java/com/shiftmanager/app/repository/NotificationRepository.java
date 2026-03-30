package com.shiftmanager.app.repository;

import com.shiftmanager.app.model.Notification;
import com.shiftmanager.app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByEmployeeAndIsReadFalse(User employee);
    
}