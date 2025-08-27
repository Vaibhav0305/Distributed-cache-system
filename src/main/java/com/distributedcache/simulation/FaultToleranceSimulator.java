package com.distributedcache.simulation;

import com.distributedcache.client.CacheClient;
import com.distributedcache.cachenode.CacheNode;
import com.distributedcache.loadbalancer.LoadBalancer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class FaultToleranceSimulator {

    private static final int NUM_NODES = 5;
    private static final int CACHE_CAPACITY_PER_NODE = 1000;
    private static final int NUM_OPERATIONS_BEFORE_FAILURE = 50000;
    private static final int NUM_OPERATIONS_AFTER_FAILURE = 20000;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Starting fault tolerance simulation...");

        // 1. Setup the Distributed Cache System
        LoadBalancer<String, String> loadBalancer = new LoadBalancer<>(NUM_NODES * 100); // 100 virtual nodes per physical node
        List<CacheNode<String, String>> cacheNodes = new ArrayList<>();
        for (int i = 0; i < NUM_NODES; i++) {
            CacheNode<String, String> node = new CacheNode<>(CACHE_CAPACITY_PER_NODE);
            cacheNodes.add(node);
            loadBalancer.addNode(node);
        }
        CacheClient<String, String> client = new CacheClient<>(loadBalancer);

        Random random = new Random();

        // 2. Populate cache with some data
        System.out.println("Populating cache with initial data...");
        for (int i = 0; i < NUM_OPERATIONS_BEFORE_FAILURE; i++) {
            String key = "key-" + i;
            String value = "value-" + i;
            client.put(key, value);
        }
        System.out.println("Initial data population complete.");

        // 3. Simulate a node failure
        System.out.println("Simulating node failure...");
        int failedNodeIndex = random.nextInt(NUM_NODES);
        CacheNode<String, String> failedNode = cacheNodes.get(failedNodeIndex);
        loadBalancer.removeNode(failedNode);
        System.out.printf("Node %d (representing %s) has failed and removed from load balancer.%n", failedNodeIndex, failedNode.toString());

        // 4. Continue operations after failure
        System.out.println("Continuing operations after node failure...");
        int successfulGets = 0;
        int failedGets = 0;

        for (int i = 0; i < NUM_OPERATIONS_AFTER_FAILURE; i++) {
            String key = "key-" + random.nextInt(NUM_OPERATIONS_BEFORE_FAILURE); // Try to get existing keys
            String value = client.get(key);
            if (value != null) {
                successfulGets++;
            } else {
                failedGets++;
            }
        }
        System.out.printf("Operations after failure: Successful GETs: %d, Failed GETs: %d%n", successfulGets, failedGets);

        // 5. Simulate adding a new node (recovery)
        System.out.println("Simulating adding a new node (recovery)...");
        CacheNode<String, String> newNode = new CacheNode<>(CACHE_CAPACITY_PER_NODE);
        loadBalancer.addNode(newNode);
        System.out.println("New node added to load balancer.");

        // 6. Continue operations after recovery
        System.out.println("Continuing operations after recovery...");
        successfulGets = 0;
        failedGets = 0;

        for (int i = 0; i < NUM_OPERATIONS_AFTER_FAILURE; i++) {
            String key = "key-" + random.nextInt(NUM_OPERATIONS_BEFORE_FAILURE); // Try to get existing keys
            String value = client.get(key);
            if (value != null) {
                successfulGets++;
            } else {
                failedGets++;
            }
        }
        System.out.printf("Operations after recovery: Successful GETs: %d, Failed GETs: %d%n", successfulGets, failedGets);

        System.out.println("Fault tolerance simulation finished.");
    }
}


