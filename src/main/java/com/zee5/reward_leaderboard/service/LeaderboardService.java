package com.zee5.reward_leaderboard.service;

import com.zee5.reward_leaderboard.config.RedisTemplateFactory;
import com.zee5.reward_leaderboard.model.LeaderboardEntry;
import com.zee5.reward_leaderboard.model.RedisNode;
import com.zee5.reward_leaderboard.model.UserRankResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaderboardService {

    private final RedisTemplateFactory redisFactory;
    private static final String KEY_PREFIX = "reward:leaderboard:";
    private final ConsistentHashRing hashRing;
    @Cacheable(value = "top-k", key = "#k")
    public List<LeaderboardEntry> getTopK(int k) {

        PriorityQueue<LeaderboardEntry> heap =
                new PriorityQueue<>(Comparator.comparing(LeaderboardEntry::getRewardPoints));
        for(RedisNode node : hashRing.getAllNodes()) {
            StringRedisTemplate redis = redisFactory.getTemplate(node.getId());
            String key = KEY_PREFIX + node.getId();
            Set<ZSetOperations.@NonNull TypedTuple<String>> enteries = redis.opsForZSet()
                    .reverseRangeWithScores(key, 0, k - 1);
            if(enteries == null) continue;
            for(var e : enteries) {
                heap.offer(new LeaderboardEntry(0, e.getValue(), e.getScore().longValue()));
                if(heap.size() > k) heap.poll();
            }
        }
        List<LeaderboardEntry> all = new ArrayList<>(heap);
        List<LeaderboardEntry> topK = all.stream()
                .sorted(Comparator.comparingLong(LeaderboardEntry::getRewardPoints).reversed())
                .limit(k)
                .toList();
        return assignRank(topK);
    }

    private List<LeaderboardEntry> assignRank(List<LeaderboardEntry> entries) {
        List<LeaderboardEntry> ranked = new ArrayList<>(entries.size());
        int rank = 1;
        for (LeaderboardEntry e : entries) {
            ranked.add(new LeaderboardEntry(
                    rank++,
                    e.getUserId(),
                    e.getRewardPoints()
            ));
        }
        return ranked;
    }

    @Cacheable(value = "user-rank", key = "#userId")
    public UserRankResponse getUserRank(String userId, int neighbors) {

        RedisNode node = hashRing.getNode(userId);
        StringRedisTemplate redisTemplate = redisFactory.getTemplate(node.getId());
        String key = KEY_PREFIX + node.getId();
        Long rank = redisTemplate.opsForZSet()
                .reverseRank(key, userId);
        if(rank == null) {
            return UserRankResponse.notFound(userId);
        }

        Set<ZSetOperations.TypedTuple<String>> range =
                redisTemplate.opsForZSet().reverseRangeWithScores(
                        key,
                        Math.max(0, rank - neighbors),
                        rank + neighbors
                );
        return UserRankResponse.from(rank,  range);
    }

   /* public List<LeaderboardEntry> getUserContext(String userId) {

        String shardKey = leaderboardShardResolver.resolve(userId);
        Long redisRank = redisTemplate.opsForZSet()
                .reverseRank(shardKey, userId);

        if (redisRank == null) {
            return List.of(); // user not on leaderboard
        }

        long start = Math.max(0, redisRank - 2);
        long end = redisRank + 2;

        Set<ZSetOperations.TypedTuple<String>> results =
                redisTemplate.opsForZSet()
                        .reverseRangeWithScores(shardKey, start, end);

        if (results == null) return List.of();

        List<LeaderboardEntry> response = new ArrayList<>();

        long currentRank = start + 1; // convert to 1-based rank

        for (ZSetOperations.TypedTuple<String> entry : results) {
            response.add(
                    new LeaderboardEntry(
                            (int) currentRank++,
                            entry.getValue(),
                            entry.getScore().longValue()
                    )
            );
        }

        return response;
    }*/


}
