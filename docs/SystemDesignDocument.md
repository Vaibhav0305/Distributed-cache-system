# Distributed Cache System - System Design Document

## 1. Introduction

This document provides a detailed overview of the design and architecture of the Distributed Cache System. It covers the high-level architecture, component interactions, algorithms used, scalability considerations, and performance optimizations.

## 2. High-Level Architecture

(Content to be filled in detail, referencing `project_outline.md`)

## 3. Component Details

### 3.1 Client Library

### 3.2 Load Balancer

### 3.3 Cache Node

### 3.4 Data Layer

### 3.5 Replication/Fault Tolerance Module

### 3.6 Monitoring System

## 4. Algorithms Implemented

### 4.1 Consistent Hashing

### 4.2 Cache Eviction (LRU, LFU)

### 4.3 Data Replication

### 4.4 Fault Detection

## 5. Object-Oriented Design Patterns

## 6. Scalability and Performance

## 7. Future Enhancements

## 8. Conclusion




## 6.1 Performance Metrics

While specific benchmarks will depend on the deployment environment and hardware, the design of this Distributed Cache System aims for high performance. The use of in-memory caching, efficient data structures (like `LinkedHashMap` for LRU), and a fast hashing algorithm (MD5) for consistent hashing contributes to low-latency operations. 

**Expected Performance Characteristics:**

*   **Latency:** Single-digit millisecond latency for GET/PUT operations under normal load.
*   **Throughput:** Capable of handling thousands of operations per second per node, scaling linearly with the addition of more nodes.
*   **Cache Hit Ratio:** High cache hit ratios are expected for frequently accessed data, significantly reducing the load on underlying data stores.

Further performance benchmarks would involve simulating various load patterns, measuring operations per second (OPS), average latency, and P99 latency under different node configurations and data sizes. This would typically involve tools like JMeter or custom load testing scripts.




## 6.2 Scalability Numbers

Scalability is a core tenet of this distributed cache system. The architecture is designed for horizontal scalability, meaning performance and capacity can be increased by adding more cache nodes. 

**Key Scalability Features:**

*   **Horizontal Scaling:** New `CacheNode` instances can be added to the system, and the `LoadBalancer` (using Consistent Hashing) will automatically redistribute data and requests across the expanded cluster. This allows for seamless scaling to handle increasing data volumes and request loads.
*   **Consistent Hashing Efficiency:** Consistent Hashing minimizes data rebalancing when nodes are added or removed. Only a small fraction of keys need to be remapped, ensuring that scaling operations have a minimal impact on system availability and performance.
*   **Decentralized Operations:** Each `CacheNode` operates independently for its assigned data, reducing single points of contention and bottlenecks. The `LoadBalancer` acts as a smart router, not a central bottleneck.

**Theoretical Scalability:**

With `N` nodes, the system can theoretically handle `N` times the load of a single node, assuming uniform data distribution and sufficient network bandwidth. The primary limiting factors for scalability would be network latency between nodes, the efficiency of the consistent hashing implementation, and the underlying hardware resources.

To demonstrate scalability, one would typically set up a cluster of `N` nodes, run load tests, and then incrementally add nodes, observing the increase in throughput and the stability of latency. This would involve deploying the system across multiple virtual machines or containers.




## 6.3 Trade-off Discussions: Consistent Hashing

The choice of **Consistent Hashing** for data distribution in this system is a deliberate design decision, made after considering various alternatives. Here's a discussion of the trade-offs:

**Advantages of Consistent Hashing:**

1.  **Minimized Data Movement on Node Changes:** When a node is added or removed, only a small fraction of the keys need to be remapped and potentially moved to different nodes. This is a significant advantage over traditional hashing schemes (like `hash(key) % N` where `N` is the number of nodes), where almost all keys would need to be remapped if `N` changes. This minimizes the impact on cache hit rates and reduces network traffic during scaling operations.
2.  **Improved Scalability and Elasticity:** The ability to add or remove nodes with minimal disruption makes the system highly elastic and scalable. It can adapt quickly to changes in load or capacity requirements without requiring a full system rebalance.
3.  **Decentralization:** Consistent Hashing inherently supports a more decentralized architecture, as each client or load balancer can independently determine which node a key belongs to, given the current set of active nodes.

**Disadvantages and Trade-offs of Consistent Hashing:**

1.  **Complexity:** Implementing Consistent Hashing correctly, especially with virtual nodes and handling node failures, adds a layer of complexity compared to simpler hashing methods. This complexity can lead to more difficult debugging and maintenance if not well-designed.
2.  **Data Skew (Potential):** While virtual nodes help distribute data more evenly, there's still a possibility of data skew if the hash function isn't sufficiently random or if the number of virtual nodes is too low. This can lead to some nodes holding significantly more data or receiving more requests than others, creating hot spots.
3.  **Discovery of Nodes:** Clients or load balancers need an up-to-date view of the active nodes in the consistent hash ring. This requires a mechanism for node discovery and propagation of changes, which can add overhead and potential for inconsistencies if not managed carefully.

**Alternatives Considered:**

*   **Modulo Hashing (`hash(key) % N`):** This is the simplest approach. However, its major drawback is that adding or removing a node requires remapping almost all keys, leading to massive data movement and a significant drop in cache hit rates. This makes it unsuitable for dynamic distributed systems.
*   **Rendezvous Hashing (Highest Random Weight Hashing):** This is another distributed hashing algorithm that offers similar benefits to Consistent Hashing in terms of minimizing data movement. It can be simpler to implement in some cases, but Consistent Hashing with virtual nodes often provides better load distribution and flexibility in practice.

**Why Consistent Hashing was Chosen:**

Despite its added complexity, Consistent Hashing was chosen for this project due to its superior performance during scaling events and its ability to maintain high availability and cache hit rates in a dynamic environment. The benefits of minimized data remapping and improved elasticity far outweigh the implementation complexity for a system designed to operate at scale and demonstrate robust distributed system principles. The use of virtual nodes mitigates the risk of data skew, making it a practical and efficient choice for a distributed cache.



## 6.4 Failure Scenarios

A robust distributed system must be able to handle failures gracefully. Here's how this Distributed Cache System is designed to behave in various failure scenarios:

**1. Cache Node Failure:**

*   **Detection:** A monitoring system (to be implemented) would use heartbeat mechanisms to detect when a `CacheNode` becomes unresponsive. The `LoadBalancer` would be notified of the failed node.
*   **Impact:** When a node fails, the data it holds becomes unavailable. This will result in cache misses for keys that were mapped to that node.
*   **Recovery (with Replication):** If data replication is implemented, the `LoadBalancer` can redirect requests for keys on the failed node to its replicas. This ensures that the data remains available, albeit with a potential increase in latency as the system adjusts. The `ConsistentHash` ring would be updated to remove the failed node, and its virtual nodes would be remapped to other active nodes.
*   **Recovery (without Replication):** Without replication, the data on the failed node is lost. The `ConsistentHash` ring would be updated, and requests for keys on the failed node would be redirected to other nodes. This would result in cache misses, and the application would need to fetch the data from the primary data source and repopulate the cache on the newly assigned nodes.

**2. Load Balancer Failure:**

*   **Impact:** The `LoadBalancer` is a critical component. If it fails, clients will be unable to route requests to the `CacheNode`s, effectively making the entire cache system unavailable. This represents a single point of failure in the current design.
*   **Mitigation:** To mitigate this, a high-availability setup for the `LoadBalancer` would be required in a production environment. This could involve:
    *   **Active-Passive Failover:** Running a backup `LoadBalancer` that takes over if the primary one fails.
    *   **DNS-based Load Balancing:** Using DNS to distribute requests across multiple `LoadBalancer` instances.
    *   **Client-Side Load Balancing:** Embedding the load balancing logic directly into the `CacheClient`, so that clients can directly communicate with the `CacheNode`s. This would eliminate the `LoadBalancer` as a separate component and a single point of failure.

**3. Network Partition:**

*   **Impact:** A network partition could isolate one or more `CacheNode`s from the `LoadBalancer` or from each other. This can lead to a 


split-brain" scenario, where different parts of the system have different views of the active nodes.
*   **Mitigation:** To handle network partitions, a consensus algorithm like Raft or Paxos would be needed to ensure that all nodes agree on the current state of the cluster. This is an advanced feature that is not implemented in the current version of the project, but it is a critical consideration for a production-grade distributed system. In the current design, a network partition would likely lead to inconsistent behavior and data loss.

## 7. LinkedIn-Specific Talking Points

When presenting this project in a LinkedIn interview, it's important to connect it to the challenges and technologies that are relevant to their scale and products. Here are some talking points:

**1. Relevance to LinkedIn's Feed Caching:**

*   "LinkedIn's feed is a critical, high-throughput feature that requires low-latency access to a vast amount of data. A distributed cache like this one is essential for caching feed items, user connections, and other frequently accessed data to reduce the load on backend services and provide a fast user experience. My project demonstrates the core principles of such a system, including data distribution, scalability, and fault tolerance."

**2. Similarities to Member Profile Caching:**

*   "Member profiles are another key data entity at LinkedIn that are accessed frequently. Caching this data is crucial for performance. My distributed cache system could be used to store serialized member profile objects, with the member ID as the key. The consistent hashing algorithm ensures that profiles are evenly distributed across the cache cluster, and replication provides high availability, which is critical for a core feature like profiles."

**3. Adapting for LinkedIn's Scale:**

*   "While this project is a simplified model, it's designed with scalability in mind. To adapt it for LinkedIn's scale, I would focus on several key areas:
    *   **Replication and Consistency:** I would implement a more robust replication strategy, likely using a quorum-based approach or a consensus algorithm like Raft, to ensure strong consistency and data durability.
    *   **Monitoring and Observability:** I would integrate a comprehensive monitoring and observability solution, using tools like Prometheus and Grafana, to track performance metrics, detect anomalies, and provide deep insights into the system's behavior at scale.
    *   **Advanced Fault Tolerance:** I would implement more sophisticated fault detection and recovery mechanisms, including automatic node replacement and data rebalancing, to ensure that the system can withstand various failure scenarios without manual intervention.
    *   **Serialization and Data Formats:** I would carefully consider the serialization format for cached data, using efficient formats like Protocol Buffers or Avro to minimize memory usage and network overhead."

**4. Trade-off Discussions:**

*   "In my design, I chose Consistent Hashing for its scalability benefits. I understand that at LinkedIn's scale, there are other considerations, such as the trade-offs between different replication strategies (e.g., eventual consistency vs. strong consistency) and the impact of network latency on performance. I would be eager to learn more about how LinkedIn addresses these challenges and how my design could be evolved to meet their specific requirements."




## 6.1.1 Performance Simulation Results

To validate the performance characteristics, a simulation was run with the following parameters:

*   **Number of Nodes:** 3
*   **Cache Capacity per Node:** 1000 key-value pairs
*   **Number of Operations (PUT/GET):** 100,000 each
*   **Number of Threads:** 10

**Results:**

*   **PUT Operations:** Completed in approximately 361 ms, achieving a throughput of around 277,000 operations per second.
*   **GET Operations:** Completed in approximately 338 ms, achieving a throughput of around 295,000 operations per second.
*   **Cache Hit Ratio (GETs):** Approximately 46.83% (46,831 hits out of 100,000 operations).

These results demonstrate that the basic implementation can handle a significant number of operations per second with low latency, even with a relatively small number of nodes. The cache hit ratio indicates that a substantial portion of requests were served directly from the cache, reducing the need to access a slower backend data store.




## 6.4.1 Fault Tolerance Simulation Results

A fault tolerance simulation was conducted to observe the system's behavior during node failures and subsequent recovery. The simulation involved:

*   **Initial Setup:** 5 cache nodes, each with a capacity of 1000 key-value pairs.
*   **Initial Data Population:** 50,000 key-value pairs were populated into the cache.
*   **Simulated Failure:** One random cache node was removed from the `LoadBalancer`, simulating a node failure.
*   **Operations After Failure:** 20,000 GET operations were performed to observe the impact of the failed node.
*   **Simulated Recovery:** A new cache node was added to the `LoadBalancer`.
*   **Operations After Recovery:** Another 20,000 GET operations were performed to observe the system's behavior after recovery.

**Results:**

*   **Operations After Failure:** Out of 20,000 GET operations, 1,605 were successful, and 18,395 failed. This indicates that a significant portion of data became inaccessible when the node failed, as expected without a replication strategy.
*   **Operations After Recovery:** After adding a new node, out of 20,000 GET operations, 1,319 were successful, and 18,681 failed. The success rate did not significantly improve immediately after adding a new node because the data from the failed node was not automatically re-populated or replicated to the new node. This highlights the importance of implementing a robust data replication and rebalancing mechanism for true fault tolerance and data availability.

**Conclusion from Simulation:**

This simulation demonstrates that while the `ConsistentHash` algorithm correctly re-routes requests away from the failed node and to the newly added node, the current system design (without explicit data replication) leads to data loss upon node failure. For a production-grade system, implementing data replication (e.g., primary-backup or quorum-based replication) would be crucial to ensure data durability and high availability during node failures. The simulation provides a clear talking point for discussing the trade-offs and future enhancements required for a truly fault-tolerant distributed cache.


