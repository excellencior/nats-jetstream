# NATS JetStream Demo Project

Welcome to the NATS JetStream Demo Project! This repository is designed to be a practical learning resource for understanding **NATS JetStream**, a next-generation streaming server for microservices.

This project demonstrates a decoupled **Publisher-Consumer** architecture using Spring Boot, Gradle (Multi-Module), and Oracle Database.

---

## 📚 Table of Contents
1. [Project Architecture](#project-architecture)
2. [Prerequisites & Setup](#prerequisites--setup)
3. [Running the Application](#running-the-application)
4. [Deep Dive: NATS JetStream Concepts](#deep-dive-nats-jetstream-concepts)
    - [Streams](#1-streams)
    - [Publishing](#2-publishing)
    - [Consuming (Push vs Pull)](#3-consuming-push-vs-pull)
    - [Key-Value Store](#4-key-value-store)
5. [Database Integration](#database-integration)
6. [Edge Cases & Best Practices](#edge-cases--best-practices)

---

## 🏗 Project Architecture

The project is refactored into a multi-module Gradle project to enforce separation of concerns:

- **`common`**: Shared domain entities and repositories.
    - Contains [MessageLog.java](file:///home/apurboturjo/Assignments/nats-jetstream-practice/common/src/main/java/com/example/natsdemo/common/model/MessageLog.java) which defines the structure of logged messages.
- **`publisher`**: The service responsible for creating streams and publishing messages.
    - Runs on **Port 8080**.
    - Exposes APIs to create streams, publish messages, and manage Key-Value data.
- **`consumer`**: The service responsible for subscribing to streams and processing messages.
    - Runs on **Port 8081**.
    - Exposes APIs to start Push or Pull consumers.

Both services connect to a shared **Oracle Database** to log the messages they process, simulating a real-world audit or persistence layer.

---

## 🛠 Prerequisites & Setup

Before running the project, ensure you have:

1.  **NATS Server**: Running locally on `localhost:4222`.
    - *Tip: You can run it via Docker: `docker run -p 4222:4222 -ti nats:latest -js`*
2.  **Oracle Database**: Running locally on `localhost:1521`.
    - Update credentials in:
        - [Publisher Properties](file:///home/apurboturjo/Assignments/nats-jetstream-practice/publisher/src/main/resources/application.properties)
        - [Consumer Properties](file:///home/apurboturjo/Assignments/nats-jetstream-practice/consumer/src/main/resources/application.properties)
3.  **Java 8+** & **Gradle**.

---

## 🚀 Running the Application

You can run the modules independently using the Gradle wrapper.

**Terminal 1: Start Publisher**
```bash
./gradlew :publisher:bootRun
```

**Terminal 2: Start Consumer**
```bash
./gradlew :consumer:bootRun
```

Once running, use the [Walkthrough Guide](file:///home/apurboturjo/.gemini/antigravity/brain/ee555738-bab5-4593-9779-4a53bcb826bb/walkthrough.md) to test the endpoints.

---

## 🧠 Deep Dive: NATS JetStream Concepts

### 1. Streams
A **Stream** in JetStream is a message store that captures messages published to specific subjects. Unlike core NATS (which is fire-and-forget), JetStream persists messages so they can be replayed or consumed later.

**Code Reference:**
- [StreamService.java](file:///home/apurboturjo/Assignments/nats-jetstream-practice/publisher/src/main/java/com/example/natsdemo/publisher/service/StreamService.java)

**Key Method:** `createStream`
- We use `JetStreamManagement` to define a stream configuration.
- **Subjects**: The stream listens to wildcards like `orders.*`. Any message sent to `orders.us` or `orders.eu` is captured by this stream.

### 2. Publishing
Publishing in JetStream is similar to core NATS but with acknowledgements (`PublishAck`). This ensures the server has received and persisted the message.

**Code Reference:**
- [PublisherService.java](file:///home/apurboturjo/Assignments/nats-jetstream-practice/publisher/src/main/java/com/example/natsdemo/publisher/service/PublisherService.java)

**Key Method:** `publishMessage`
- `jetStream.publish(...)` returns a `PublishAck`.
- **Edge Case**: If the stream is full or the server is down, this call might throw an exception. We wrap `JetStreamApiException` in a runtime exception for cleaner controller handling.

### 3. Consuming (Push vs Pull)
JetStream supports two consumption models.

#### A. Push Consumers
The server *pushes* messages to the client as they arrive. This is good for real-time, low-latency processing.

**Code Reference:**
- [ConsumerService.java](file:///home/apurboturjo/Assignments/nats-jetstream-practice/consumer/src/main/java/com/example/natsdemo/consumer/service/ConsumerService.java) (Method: `startPushConsumer`)

**Mechanism:**
- We use a `Dispatcher` to handle messages asynchronously.
- **Durable Name**: `durable(durableName)` ensures the server tracks the consumer's position. If the consumer restarts, it resumes from where it left off.

#### B. Pull Consumers
The client *requests* a batch of messages from the server. This is ideal for batch processing or controlling flow rate (backpressure).

**Code Reference:**
- [ConsumerService.java](file:///home/apurboturjo/Assignments/nats-jetstream-practice/consumer/src/main/java/com/example/natsdemo/consumer/service/ConsumerService.java) (Method: `pullMessages`)

**Mechanism:**
- `sub.fetch(batchSize, timeout)` blocks until messages are available or timeout occurs.
- **Control**: You decide when to ask for more work, preventing the application from being overwhelmed.

### 4. Key-Value Store
JetStream includes a Key-Value (KV) store layer built on top of streams. It allows you to store configuration, state, or simple data blobs.

**Code Reference:**
- [KeyValueService.java](file:///home/apurboturjo/Assignments/nats-jetstream-practice/publisher/src/main/java/com/example/natsdemo/publisher/service/KeyValueService.java)

**Functionality:**
- `createBucket`: Creates a KV bucket (backed by a stream).
- `putValue` / `getValue`: Simple atomic operations.

---

## 💾 Database Integration

We use a shared Oracle Database to log messages. This demonstrates how to bridge the async messaging world with synchronous transactional databases.

**Entity:** [MessageLog.java](file:///home/apurboturjo/Assignments/nats-jetstream-practice/common/src/main/java/com/example/natsdemo/common/model/MessageLog.java)
**Repository:** [MessageLogRepository.java](file:///home/apurboturjo/Assignments/nats-jetstream-practice/common/src/main/java/com/example/natsdemo/common/repository/MessageLogRepository.java)

**Workflow:**
1. Consumer receives a NATS message.
2. Extracts payload.
3. Saves a `MessageLog` entity to Oracle DB.
4. **Acknowledges (`msg.ack()`)** the NATS message.

> **Important**: We acknowledge the message *after* DB save. If DB save fails, the message is not acknowledged and will be redelivered (depending on consumer config), ensuring **At-Least-Once Delivery**.

---

## ⚠️ Edge Cases & Best Practices

1.  **Message Acknowledgement (`ack`)**:
    - Always `ack()` messages after successful processing.
    - If you forget to `ack()`, JetStream will redeliver the message after the `AckWait` period (default 30s).
    - **Code**: See `msg.ack()` in [ConsumerService.java](file:///home/apurboturjo/Assignments/nats-jetstream-practice/consumer/src/main/java/com/example/natsdemo/consumer/service/ConsumerService.java).

2.  **Exception Handling**:
    - `JetStreamApiException` is a checked exception. In this project, we wrap it in `RuntimeException` to simplify the service layer, but in production, you might want specific recovery strategies (e.g., retry on timeout).

3.  **Durable Consumers**:
    - Always use durable consumers for production services. Without a durable name, if your service crashes, it might miss messages sent while it was down.

4.  **Stream Limits**:
    - Streams have limits (size, age, max messages). By default, we used default config, but you should configure `RetentionPolicy` (WorkQueue vs Limits) based on your use case.

5.  **Idempotency**:
    - Since JetStream guarantees *at-least-once* delivery, your consumer might receive the same message twice (e.g., if `ack` is lost). Ensure your DB logic is idempotent (e.g., check if ID exists before inserting).

---

Happy Coding! 🚀
