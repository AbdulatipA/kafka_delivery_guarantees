package com.example.notificationservice.kafka;

import com.example.notificationservice.entity.Notification;
import com.example.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationListener {

    private final NotificationRepository notificationRepository;

//    @KafkaListener(topics = "${kafka.topics}", groupId = "${kafka.group-id}")
//    public void listen(String message){
//        log.info("Пришло сообщение в NotificationService: {}", message);
//        Notification notification = new Notification();
//        notification.setMessage(message);
//        notification.setProcessedAt(LocalDateTime.now());
//        notificationRepository.save(notification);
//    }

    @KafkaListener(topics = "${kafka.topics}", groupId = "${kafka.group-id}")
    public void listen(ConsumerRecord<String, String> record) {

        // 1. Получаем само сообщение
        String message = record.value();

        // 2. Получаем офсет, партицию, ключ и топик
        long offset = record.offset();
        int partition = record.partition();
        String key = record.key();
        String topic = record.topic();

        log.info("Пришло сообщение в NotificationService: {}", message);
        log.info("Metadata -> Topic: {}, Partition: {}, Offset: {}, Key: {}",
                topic, partition, offset, key);

        Notification notification = new Notification();
        notification.setMessage(message);
        notification.setProcessedAt(LocalDateTime.now());
        // Можно сохранить и метаданные, если нужно для дебага/аудита
        // notification.setKafkaOffset(offset);

        notificationRepository.save(notification);
    }
}
