package org.example.emailservice;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/emails")
public class EmailController {

    private final ProcessedEventRepo processedEventRepo;

    @GetMapping("/all")
    public ResponseEntity<List<ProcessedEvents>> getEmails() {
        List<ProcessedEvents> processedEvents = processedEventRepo.findAll();
        return ResponseEntity.ok(processedEvents);
    }


}
