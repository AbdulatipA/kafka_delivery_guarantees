package com.example.notificationservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications"/*, indexes = @Index(name = "idx_users_massage", columnList = "message")*/)
@Data
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String message;

    private LocalDateTime processedAt;

}

//public interface UserSummary {
//    Integer getStatus();
//    String getEmail();
//}


//
//@Query("SELECT u.status as status, u.email as email FROM User u WHERE u.status = :status")
//List<UserSummary> findSummaryByStatus(@Param("status") Integer status);