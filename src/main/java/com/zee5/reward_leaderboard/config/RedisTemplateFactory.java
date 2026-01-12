package com.zee5.reward_leaderboard.config;

import com.zee5.reward_leaderboard.model.RedisNode;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class RedisTemplateFactory {

    private final Map<String, StringRedisTemplate> templates =  new HashMap<>();

    public RedisTemplateFactory(LeaderboardHashRingConfig config) {
        if (config.getRedisNodes() == null || config.getRedisNodes().isEmpty()) {
            throw new IllegalStateException(
                    "leaderboard.redis-nodes is not configured or empty"
            );
        }
        config.getRedisNodes().forEach(node -> {
            LettuceConnectionFactory factory =
                    new LettuceConnectionFactory(node.getHost(), node.getPort());
            factory.afterPropertiesSet();
            StringRedisTemplate template = new StringRedisTemplate();
            template.setConnectionFactory(factory);
            template.afterPropertiesSet();
            templates.put(node.getId(), template);
        });
    }

    public StringRedisTemplate getTemplate(String nodeId) {
        return templates.get(nodeId);
    }
}
