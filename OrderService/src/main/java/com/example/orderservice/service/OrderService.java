package com.example.orderservice.service;

import com.example.orderservice.dto.OrderDTO;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OutboxEvent;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.repository.OutboxRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class OrderService {
    private ObjectMapper objectMapper;

    private OutboxRepository outboxRepository;
    private OrderRepository orderRepository;

    private final KafkaTemplate<String, String> atMostOnceKafkaTemplate;
    private final KafkaTemplate<String, String> atLeastOnceKafkaTemplate;
    private final KafkaTemplate<String, String> exactlyOnceKafkaTemplate;


    @Transactional
    public Order saveOrder(OrderDTO orderDTO){
        Order order = new Order();
        order.setCreatedAt(LocalDateTime.now());
        order.setAmount(orderDTO.getAmount());
        order.setCustomerName(orderDTO.getCustomerName());
        Order savedOrder = orderRepository.save(order);

        String eventID = UUID.randomUUID().toString();
//        String eventID = "test";

        createOutboxEvent(eventID, "ORDER_CREATED", "log-events", savedOrder);
        createOutboxEvent(eventID, "ORDER_CREATED", "order-events", savedOrder);
        createOutboxEvent(eventID, "ORDER_CREATED", "email-events", savedOrder);
        return savedOrder;
    }

    public void createOutboxEvent(String eventId, String eventType, String topicName, Object data) {
        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setCreatedAt(LocalDateTime.now());
        outboxEvent.setSent(false);
        outboxEvent.setEventType(eventType);
        outboxEvent.setTopicName(topicName);
        outboxEvent.setEventID(eventId);

        try {
            String jsonPayload = objectMapper.writeValueAsString(data);
            outboxEvent.setPayload(jsonPayload);
            outboxRepository.save(outboxEvent);

        } catch (JsonProcessingException e) {
            log.error(e.getMessage());
        }
    }

    @Scheduled(fixedRate = 5000)
    @Transactional
    public void sendOutboxEvents(){
        List<OutboxEvent> allByStatus = outboxRepository.getAllBySent(false);
        for (OutboxEvent event : allByStatus) {
            try {
                sendWithRetry(event.getTopicName(), event.getEventID(), event.getPayload());
                event.setSent(true);
                outboxRepository.save(event);
                log.info("Sent event {}", event.getId());
            } catch (Exception e){
                //3-5 раз повторно отправить событие в кафку если
                // не отправилось или если не сохранилось залогировтаь и попробоватьс снова сохранить
            }
        }
    }

    public void sendWithRetry(String topic, String key, String payload) {

        if (topic.equals("order-events")) {
            atLeastOnceKafkaTemplate.send(topic, key, payload);
        }

        if (topic.equals("log-events")) {
            atMostOnceKafkaTemplate.send(topic, key, payload);
        }

        if (topic.equals("email-events")) {
            log.info("сообщение доставлено в топик");
            exactlyOnceKafkaTemplate.send(topic, key, payload);
        }
    }
}
