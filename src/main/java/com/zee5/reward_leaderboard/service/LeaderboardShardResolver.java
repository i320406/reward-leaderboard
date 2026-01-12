package com.zee5.reward_leaderboard.service;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.IntStream;

@Component
public class LeaderboardShardResolver {

    private static final int SHARD_COUNT = 16;
    private static final String PREFIX = "leaderboard:global:shard-";

    public String resolve(String userId) {
        int shard = Math.abs(userId.hashCode()) % SHARD_COUNT;
        return PREFIX + shard;
    }

    public List<String> allShardKeys() {
        return IntStream.range(0, SHARD_COUNT)
                .mapToObj(i -> PREFIX + i)
                .toList();
    }

}
