package com.zee5.reward_leaderboard.config;

import com.zee5.reward_leaderboard.model.RedisNode;
import com.zee5.reward_leaderboard.service.ConsistentHashRing;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;

import java.util.List;

@ConfigurationProperties(prefix = "leaderboard")
@Data
public class LeaderboardHashRingConfig {

    private final List<RedisNode> redisNodes;
    private final int virtualNodes;

    @Bean
    public ConsistentHashRing hashRing() {
        return new ConsistentHashRing(redisNodes, virtualNodes);
    }
}
