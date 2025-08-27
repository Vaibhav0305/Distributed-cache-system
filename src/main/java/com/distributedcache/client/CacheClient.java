package com.distributedcache.client;

import com.distributedcache.loadbalancer.LoadBalancer;

public class CacheClient<K, V> {

    private final LoadBalancer<K, V> loadBalancer;

    public CacheClient(LoadBalancer<K, V> loadBalancer) {
        this.loadBalancer = loadBalancer;
    }

    public void put(K key, V value) {
        loadBalancer.put(key, value);
    }

    public V get(K key) {
        return loadBalancer.get(key);
    }

    public void delete(K key) {
        loadBalancer.delete(key);
    }
}


