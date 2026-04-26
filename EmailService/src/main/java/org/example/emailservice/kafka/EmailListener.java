package org.example.emailservice.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.emailservice.ProcessedEventRepo;
import org.example.emailservice.ProcessedEvents;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailListener {

    private final ProcessedEventRepo processedEventRepo;

    @KafkaListener(topics = "${kafka.topics}", groupId = "${kafka.group-id}")
    public void listen(String message, @Header(KafkaHeaders.RECEIVED_KEY) String key){
        log.info("EmailService прочел сообщение" + message);


        if (processedEventRepo.existsByEventId(key)) {
            log.info("Такое ссобщение с ключем {} уже было обработано", key);
            return;
        }

        try {
            ProcessedEvents processedEvents = new ProcessedEvents();
            processedEvents.setEventId(key);
            processedEvents.setProcessedAt(LocalDateTime.now());
            processedEventRepo.save(processedEvents);

            log.info("Сообщение с ключем {} успешно обработано", key);
        } catch (Exception e) {
            throw e;
        }
    }
}





