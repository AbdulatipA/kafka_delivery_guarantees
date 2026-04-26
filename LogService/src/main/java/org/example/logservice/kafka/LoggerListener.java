package org.example.logservice.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class LoggerListener {

    @KafkaListener(topics = "${kafka.topics}", groupId = "${kafka.group-id}")
    public void listen(String message) {
        log.info("Пришло сообщение в LogService: {}", message);
    }
}
