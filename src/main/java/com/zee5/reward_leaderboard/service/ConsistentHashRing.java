package com.zee5.reward_leaderboard.service;

import com.google.common.hash.Hashing;
import com.zee5.reward_leaderboard.model.RedisNode;

import java.util.*;

public class ConsistentHashRing {

    private final SortedMap<Long, RedisNode> ring = new TreeMap<>();

    private final int virtualNodes;

    public ConsistentHashRing(List<RedisNode> redisNodes, int virtualNodes) {
        this.virtualNodes = virtualNodes;
        redisNodes.forEach(this::addNode);
    }

    private void addNode(RedisNode redisNode) {
        for(int i = 0; i < virtualNodes; i++) {
            long hash = hash(redisNode.getId() + "-vn-" + i);
            ring.put(hash, redisNode);
        }
    }

    public RedisNode getNode(String key) {
        if(ring.isEmpty()) {
            throw new IllegalStateException("Hash ring is empty");
        }

        long hash = hash(key);
        SortedMap<Long, RedisNode> tail = ring.tailMap(hash);

        Long  nodeHash = tail.isEmpty()
                ? ring.firstKey()
                : tail.firstKey();

        return ring.get(nodeHash);
    }

    public Set<RedisNode> getAllNodes() {
        return new HashSet<>(ring.values());
    }

    private long hash(String key) {
        return Hashing.murmur3_128()
                .hashUnencodedChars(key)
                .asLong();
    }
}
