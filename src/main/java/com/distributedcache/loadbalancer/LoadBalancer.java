package com.distributedcache.loadbalancer;

import com.distributedcache.consistenthashing.ConsistentHash;
import com.distributedcache.consistenthashing.MD5HashFunction;
import com.distributedcache.cachenode.CacheNode;

import java.util.List;
import java.util.ArrayList;

public class LoadBalancer<K, V> {

    private ConsistentHash<CacheNode<K, V>> consistentHash;
    private List<CacheNode<K, V>> nodes;

    public LoadBalancer(int numberOfReplicas) {
        this.nodes = new ArrayList<>();
        this.consistentHash = new ConsistentHash<>(new MD5HashFunction(), numberOfReplicas, new ArrayList<>());
    }

    public void addNode(CacheNode<K, V> node) {
        nodes.add(node);
        consistentHash.add(node);
    }

    public void removeNode(CacheNode<K, V> node) {
        nodes.remove(node);
        consistentHash.remove(node);
    }

    public CacheNode<K, V> getNode(K key) {
        return consistentHash.get(key);
    }

    public void put(K key, V value) {
        CacheNode<K, V> node = getNode(key);
        if (node != null) {
            node.put(key, value);
        }
    }

    public V get(K key) {
        CacheNode<K, V> node = getNode(key);
        if (node != null) {
            return node.get(key);
        }
        return null;
    }

    public void delete(K key) {
        CacheNode<K, V> node = getNode(key);
        if (node != null) {
            node.delete(key);
        }
    }
}


