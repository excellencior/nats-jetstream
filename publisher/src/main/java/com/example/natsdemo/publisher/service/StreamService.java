package com.example.natsdemo.publisher.service;

import io.nats.client.JetStreamManagement;
import io.nats.client.api.StreamConfiguration;
import io.nats.client.api.StreamInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class StreamService {

    private final JetStreamManagement jetStreamManagement;

    /**
     * Creates a new JetStream stream.
     *
     * @param streamName The name of the stream.
     * @param subjects   The subjects to bind to the stream.
     * @return StreamInfo containing details about the created stream.
     * @throws IOException
     * @throws io.nats.client.JetStreamApiException
     */
    public StreamInfo createStream(String streamName, String... subjects) throws IOException {
        StreamConfiguration sc = StreamConfiguration.builder()
                .name(streamName)
                .subjects(subjects)
                .build();

        // Add or update the stream
        try {
            return jetStreamManagement.addStream(sc);
        } catch (io.nats.client.JetStreamApiException e) {
            throw new RuntimeException(e);
        }
    }

    public StreamInfo getStreamInfo(String streamName) throws IOException {
        try {
            return jetStreamManagement.getStreamInfo(streamName);
        } catch (io.nats.client.JetStreamApiException e) {
            throw new RuntimeException(e);
        }
    }
}
