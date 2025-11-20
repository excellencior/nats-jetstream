package com.example.natsdemo.consumer.controller;

import com.example.natsdemo.consumer.service.ConsumerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/consumer")
@RequiredArgsConstructor
public class ConsumerController {

    private final ConsumerService consumerService;

    @PostMapping("/subscribe/push")
    public ResponseEntity<String> startPushConsumer(@RequestBody Map<String, String> payload) {
        try {
            String streamName = payload.get("streamName");
            String subject = payload.get("subject");
            String durableName = payload.get("durableName");
            consumerService.startPushConsumer(streamName, subject, durableName);
            return ResponseEntity.ok("Push consumer started for subject: " + subject);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error starting push consumer: " + e.getMessage());
        }
    }

    @PostMapping("/subscribe/pull")
    public ResponseEntity<String> pullMessages(@RequestBody Map<String, Object> payload) {
        try {
            String streamName = (String) payload.get("streamName");
            String subject = (String) payload.get("subject");
            String durableName = (String) payload.get("durableName");
            int batchSize = (int) payload.get("batchSize");
            consumerService.pullMessages(streamName, subject, durableName, batchSize);
            return ResponseEntity.ok("Pulled messages successfully. Check logs/DB.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error pulling messages: " + e.getMessage());
        }
    }
}
