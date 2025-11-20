package com.example.natsdemo.common.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "message_logs")
@Data
@NoArgsConstructor
public class MessageLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String subject;

    @Lob
    private String payload;

    private String consumerType; // PUSH or PULL

    private LocalDateTime receivedAt;

    public MessageLog(String subject, String payload, String consumerType) {
        this.subject = subject;
        this.payload = payload;
        this.consumerType = consumerType;
        this.receivedAt = LocalDateTime.now();
    }
}
