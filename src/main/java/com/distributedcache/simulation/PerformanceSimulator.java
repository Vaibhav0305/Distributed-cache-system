package com.distributedcache.simulation;

import com.distributedcache.client.CacheClient;
import com.distributedcache.cachenode.CacheNode;
import com.distributedcache.loadbalancer.LoadBalancer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class PerformanceSimulator {

    private static final int NUM_NODES = 3;
    private static final int CACHE_CAPACITY_PER_NODE = 1000;
    private static final int NUM_OPERATIONS = 100000;
    private static final int NUM_THREADS = 10;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Starting performance simulation...");

        // 1. Setup the Distributed Cache System
        LoadBalancer<String, String> loadBalancer = new LoadBalancer<>(NUM_NODES * 100); // 100 virtual nodes per physical node
        List<CacheNode<String, String>> cacheNodes = new ArrayList<>();
        for (int i = 0; i < NUM_NODES; i++) {
            CacheNode<String, String> node = new CacheNode<>(CACHE_CAPACITY_PER_NODE);
            cacheNodes.add(node);
            loadBalancer.addNode(node);
        }
        CacheClient<String, String> client = new CacheClient<>(loadBalancer);

        // 2. Simulate PUT operations
        System.out.println("Simulating PUT operations...");
        long putStartTime = System.nanoTime();
        ExecutorService putExecutor = Executors.newFixedThreadPool(NUM_THREADS);
        Random random = new Random();

        for (int i = 0; i < NUM_OPERATIONS; i++) {
            final int opIndex = i;
            putExecutor.submit(() -> {
                String key = "key-" + opIndex;
                String value = "value-" + opIndex;
                client.put(key, value);
            });
        }
        putExecutor.shutdown();
        putExecutor.awaitTermination(1, TimeUnit.MINUTES);
        long putEndTime = System.nanoTime();
        long putDurationMs = TimeUnit.NANOSECONDS.toMillis(putEndTime - putStartTime);
        System.out.printf("PUT operations completed in %d ms. Ops/sec: %.2f%n", putDurationMs, (double) NUM_OPERATIONS / putDurationMs * 1000);

        // 3. Simulate GET operations
        System.out.println("Simulating GET operations...");
        long getStartTime = System.nanoTime();
        ExecutorService getExecutor = Executors.newFixedThreadPool(NUM_THREADS);
        AtomicLong hitCount = new AtomicLong(0);
        AtomicLong missCount = new AtomicLong(0);

        for (int i = 0; i < NUM_OPERATIONS; i++) {
            final int opIndex = random.nextInt(NUM_OPERATIONS * 2); // Some keys might not exist
            getExecutor.submit(() -> {
                String key = "key-" + opIndex;
                String value = client.get(key);
                if (value != null) {
                    hitCount.incrementAndGet();
                } else {
                    missCount.incrementAndGet();
                }
            });
        }
        getExecutor.shutdown();
        getExecutor.awaitTermination(1, TimeUnit.MINUTES);
        long getEndTime = System.nanoTime();
        long getDurationMs = TimeUnit.NANOSECONDS.toMillis(getEndTime - getStartTime);
        System.out.printf("GET operations completed in %d ms. Ops/sec: %.2f%n", getDurationMs, (double) NUM_OPERATIONS / getDurationMs * 1000);
        System.out.printf("Cache Hits: %d, Cache Misses: %d, Hit Ratio: %.2f%%%n", hitCount.get(), missCount.get(), (double) hitCount.get() / (hitCount.get() + missCount.get()) * 100);

        System.out.println("Performance simulation finished.");
    }
}


