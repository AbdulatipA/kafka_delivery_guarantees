package com.example.notificationservice.service;

import com.example.notificationservice.entity.Notification;
import com.example.notificationservice.repository.NotificationRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class NotificationService {

    private NotificationRepository notificationRepository;

    Notification save(Notification notification){
        return notificationRepository.save(notification);
    }

    Optional<Notification> getById(Long id){
        return notificationRepository.findById(id);
    }

    List<Notification> getAll(){
        return notificationRepository.findAll();
    }

}
