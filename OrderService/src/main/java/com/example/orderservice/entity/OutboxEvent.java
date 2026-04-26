package com.example.orderservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "outbox")
public class OutboxEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;



    private String eventType; // Например: ORDER_CREATED
    private String payload;   // JSON с данными заказа
    private boolean sent;     // Флаг отправки
    private LocalDateTime createdAt;
    private String eventID;

    private String topicName;
}
