package com.distributedcache.consistenthashing;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ConsistentHashTest {

    private ConsistentHash<String> consistentHash;
    private Set<String> nodes;

    @Before
    public void setUp() {
        nodes = new HashSet<>(Arrays.asList("NodeA", "NodeB", "NodeC"));
        consistentHash = new ConsistentHash<>(new MD5HashFunction(), 3, nodes);
    }

    @Test
    public void testGetNode() {
        String node1 = consistentHash.get("key1");
        assertNotNull(node1);
        assertTrue(nodes.contains(node1));

        String node2 = consistentHash.get("key2");
        assertNotNull(node2);
        assertTrue(nodes.contains(node2));

        // Should return the same node for the same key
        assertEquals(node1, consistentHash.get("key1"));
    }

    @Test
    public void testAddNode() {
        String newNode = "NodeD";
        consistentHash.add(newNode);
        nodes.add(newNode);

        String node = consistentHash.get("key3");
        assertNotNull(node);
        assertTrue(nodes.contains(node));
    }

    @Test
    public void testRemoveNode() {
        String nodeToRemove = "NodeA";
        consistentHash.remove(nodeToRemove);
        nodes.remove(nodeToRemove);

        String node = consistentHash.get("key4");
        assertNotNull(node);
        assertFalse(node.equals(nodeToRemove));
        assertTrue(nodes.contains(node));
    }

    @Test
    public void testEmptyCircle() {
        ConsistentHash<String> emptyHash = new ConsistentHash<>(new MD5HashFunction(), 3, new HashSet<>());
        assertNull(emptyHash.get("someKey"));
    }
}


