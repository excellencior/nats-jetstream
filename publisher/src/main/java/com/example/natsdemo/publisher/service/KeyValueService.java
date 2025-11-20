package com.example.natsdemo.publisher.service;

import io.nats.client.KeyValue;
import io.nats.client.KeyValueManagement;
import io.nats.client.api.KeyValueConfiguration;
import io.nats.client.api.KeyValueEntry;
import io.nats.client.api.KeyValueStatus;
import io.nats.client.Connection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class KeyValueService {

    private final Connection connection;

    /**
     * Creates a Key-Value bucket.
     *
     * @param bucketName The name of the bucket.
     * @return KeyValueStatus
     * @throws IOException
     */
    public KeyValueStatus createBucket(String bucketName) throws IOException {
        KeyValueManagement kvm = connection.keyValueManagement();
        KeyValueConfiguration kvc = KeyValueConfiguration.builder()
                .name(bucketName)
                .build();
        try {
            return kvm.create(kvc);
        } catch (io.nats.client.JetStreamApiException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Puts a value into the KV store.
     *
     * @param bucketName The bucket name.
     * @param key        The key.
     * @param value      The value.
     * @throws IOException
     * @throws io.nats.client.JetStreamApiException
     */
    public void putValue(String bucketName, String key, String value) throws IOException {
        KeyValue kv = connection.keyValue(bucketName);
        try {
            kv.put(key, value.getBytes(StandardCharsets.UTF_8));
        } catch (io.nats.client.JetStreamApiException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Gets a value from the KV store.
     *
     * @param bucketName The bucket name.
     * @param key        The key.
     * @return The value as a String.
     * @throws IOException
     * @throws io.nats.client.JetStreamApiException
     */
    public String getValue(String bucketName, String key) throws IOException {
        KeyValue kv = connection.keyValue(bucketName);
        KeyValueEntry entry;
        try {
            entry = kv.get(key);
        } catch (io.nats.client.JetStreamApiException e) {
            throw new RuntimeException(e);
        }
        if (entry != null) {
            return new String(entry.getValue(), StandardCharsets.UTF_8);
        }
        return null;
    }
}
