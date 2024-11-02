# Axon Framework

```yaml
axon:
  eventhandling:
    processors:
      myProcessorName:
        mode: tracking   # or subscribing/pooled-streaming
```

### 1. **Tracking Mode**

- **Description**: In **tracking mode**, an Event Processor tracks events in the event stream using tokens to keep track
  of its position. This mode enables event replay and allows the processor to resume from where it left off if it was
  paused or failed.
- **Use Case**: Useful for applications where the processing needs to be continuous, resilient, and capable of replaying
  past events to rebuild projections or recover states.
- **Advantages**:
    - Supports event replay.
    - Maintains processing state.
    - Can be scaled horizontally by splitting event processing across multiple threads or nodes.
- **Considerations**: Requires maintaining tokens in a persistent storage (e.g., a database), adding complexity and
  resource usage.

### 2. **Subscribing Mode**

- **Description**: In **subscribing mode**, the Event Processor subscribes directly to the event bus and processes
  events as they are published in real-time. It processes events on the publishing thread, ensuring low latency for
  real-time processing.
- **Use Case**: Suitable for use cases where real-time event handling is essential and event replay capabilities are not
  required.
- **Advantages**:
    - Simple to set up.
    - Lower latency as it processes events immediately after they are published.
- **Considerations**: It does not support event replay, and if the processor is unavailable, any events published during
  that time may be missed.

### 3. **Pooled Streaming Mode**

- **Description**: This is a newer mode that combines features of both **tracking** and **subscribing** modes. **Pooled
  streaming** allows for multi-threaded event processing, where events are fetched and processed using a pool of
  threads. This mode improves processing performance while still maintaining the ability to use tokens for tracking and
  replay.
- **Use Case**: Ideal for use cases requiring a balance between real-time processing and the ability to replay events,
  with scalability for higher throughput.
- **Advantages**:
    - Improved parallel processing and throughput.
    - Supports event replay.
    - More efficient use of resources with a thread pool.
- **Considerations**: It requires more complex configuration and resource management compared to the other modes.

### Summary of Use Cases:

- **Tracking Mode**: When you need resilience, event replay, and horizontal scalability.
- **Subscribing Mode**: For simple, real-time event handling without the need for replay.
- **Pooled Streaming Mode**: For high-performance use cases that need scalability, parallelism, and replay capabilities.

These modes are configured in the `application.properties` or `application.yml` file under the specific processor name.
For example: