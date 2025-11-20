package com.example.natsdemo.publisher.controller;

import com.example.natsdemo.publisher.service.KeyValueService;
import com.example.natsdemo.publisher.service.PublisherService;
import com.example.natsdemo.publisher.service.StreamService;
import io.nats.client.api.PublishAck;
import io.nats.client.api.StreamInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/publisher")
@RequiredArgsConstructor
public class PublisherController {

    private final StreamService streamService;
    private final PublisherService publisherService;
    private final KeyValueService keyValueService;

    @PostMapping("/stream")
    public ResponseEntity<String> createStream(@RequestBody Map<String, Object> payload) {
        try {
            String streamName = (String) payload.get("streamName");
            String subject = (String) payload.get("subject");
            StreamInfo info = streamService.createStream(streamName, subject);
            return ResponseEntity.ok("Stream created: " + info.getConfiguration().getName());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error creating stream: " + e.getMessage());
        }
    }

    @PostMapping("/publish")
    public ResponseEntity<String> publishMessage(@RequestBody Map<String, String> payload) {
        try {
            String subject = payload.get("subject");
            String message = payload.get("message");
            PublishAck ack = publisherService.publishMessage(subject, message);
            return ResponseEntity.ok("Message published. Seq: " + ack.getSeqno());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error publishing message: " + e.getMessage());
        }
    }

    @PostMapping("/kv/{bucket}/{key}")
    public ResponseEntity<String> putKeyValue(@PathVariable String bucket, @PathVariable String key,
            @RequestBody String value) {
        try {
            keyValueService.createBucket(bucket); // Ensure bucket exists
            keyValueService.putValue(bucket, key, value);
            return ResponseEntity.ok("Value set for key: " + key);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error putting KV: " + e.getMessage());
        }
    }

    @GetMapping("/kv/{bucket}/{key}")
    public ResponseEntity<String> getKeyValue(@PathVariable String bucket, @PathVariable String key) {
        try {
            String value = keyValueService.getValue(bucket, key);
            if (value == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(value);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error getting KV: " + e.getMessage());
        }
    }
}
