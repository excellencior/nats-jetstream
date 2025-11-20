package com.example.natsdemo.publisher.service;

import io.nats.client.JetStream;
import io.nats.client.api.PublishAck;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class PublisherService {

    private final JetStream jetStream;

    /**
     * Publishes a message to a subject.
     *
     * @param subject The subject to publish to.
     * @param message The message payload.
     * @return PublishAck containing the stream and sequence number.
     * @throws IOException
     * @throws io.nats.client.JetStreamApiException
     */
    public PublishAck publishMessage(String subject, String message) throws IOException {
        try {
            return jetStream.publish(subject, message.getBytes(StandardCharsets.UTF_8));
        } catch (io.nats.client.JetStreamApiException e) {
            throw new RuntimeException(e);
        }
    }
}
