package org.example.emailservice;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "processed_events")
@Data
public class ProcessedEvents {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private long id;

    private String eventId;

    private LocalDateTime processedAt;
}
