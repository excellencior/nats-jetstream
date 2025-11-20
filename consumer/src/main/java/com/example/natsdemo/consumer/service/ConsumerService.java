package com.example.natsdemo.consumer.service;

import com.example.natsdemo.common.model.MessageLog;
import com.example.natsdemo.common.repository.MessageLogRepository;
import io.nats.client.Connection;
import io.nats.client.Dispatcher;
import io.nats.client.JetStream;
import io.nats.client.JetStreamSubscription;
import io.nats.client.Message;
import io.nats.client.JetStreamApiException;
import io.nats.client.MessageHandler;
import io.nats.client.PushSubscribeOptions;
import io.nats.client.PullSubscribeOptions;
import io.nats.client.api.ConsumerConfiguration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConsumerService {

    private final JetStream jetStream;
    private final Connection connection;
    private final MessageLogRepository messageLogRepository;

    /**
     * Starts a Push Consumer.
     *
     * @param streamName  The stream to subscribe to.
     * @param subject     The subject to filter on.
     * @param durableName The durable name for the consumer.
     * @return The dispatcher ID.
     * @throws IOException
     * @throws io.nats.client.JetStreamApiException
     */
    public void startPushConsumer(String streamName, String subject, String durableName)
            throws IOException {
        // Configure Push Consumer options
        ConsumerConfiguration cc = ConsumerConfiguration.builder()
                .durable(durableName)
                .build();

        PushSubscribeOptions pso = PushSubscribeOptions.builder()
                .stream(streamName)
                .configuration(cc)
                .build();

        // Create a dispatcher to handle messages asynchronously
        Dispatcher dispatcher = connection.createDispatcher();

        // Subscribe
        try {
            jetStream.subscribe(subject, dispatcher, msg -> {
                String payload = new String(msg.getData(), StandardCharsets.UTF_8);
                System.out.println("Received Push Message: " + payload);

                // Log to DB
                messageLogRepository.save(new MessageLog(msg.getSubject(), payload, "PUSH"));

                msg.ack();
            }, false, pso);
        } catch (JetStreamApiException e) {
            throw new RuntimeException("Error starting push consumer", e);
        }
    }

    /**
     * Fetches messages using a Pull Consumer.
     *
     * @param streamName  The stream to subscribe to.
     * @param subject     The subject to filter on.
     * @param durableName The durable name for the consumer.
     * @param batchSize   Number of messages to pull.
     * @return List of messages (processed and logged).
     * @throws IOException
     * @throws io.nats.client.JetStreamApiException
     * @throws InterruptedException
     */
    public void pullMessages(String streamName, String subject, String durableName, int batchSize)
            throws IOException, InterruptedException {
        // Configure Pull Consumer options
        ConsumerConfiguration cc = ConsumerConfiguration.builder()
                .durable(durableName)
                .build();

        PullSubscribeOptions pso = PullSubscribeOptions.builder()
                .stream(streamName)
                .configuration(cc)
                .build();

        // Create subscription
        JetStreamSubscription sub;
        try {
            sub = jetStream.subscribe(subject, pso);
        } catch (JetStreamApiException e) {
            throw new RuntimeException("Error starting pull consumer", e);
        }

        // Fetch messages
        List<Message> messages = sub.fetch(batchSize, 1000); // Wait up to 1 second

        for (Message msg : messages) {
            String payload = new String(msg.getData(), StandardCharsets.UTF_8);
            System.out.println("Received Pull Message: " + payload);

            // Log to DB
            messageLogRepository.save(new MessageLog(msg.getSubject(), payload, "PULL"));

            msg.ack();
        }
    }
}
