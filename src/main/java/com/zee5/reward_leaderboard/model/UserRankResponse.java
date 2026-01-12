package com.zee5.reward_leaderboard.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserRankResponse {
    private String userId;

    private long rank;

    private long rewardPoints;

    private NeighborRanks neighbors;

    private boolean found;

    private String message;

    public static UserRankResponse notFound(String userId) {

        return UserRankResponse.builder()
                .userId(userId)
                .found(false)
                .message("User not found in leaderboard")
                .build();
    }

    public static UserRankResponse from(
            long selfRank0Based,
            Set<ZSetOperations.TypedTuple<String>> range
    ) {
        long selfRank = selfRank0Based + 1;

        RankEntry self = null;
        List<RankEntry> above = new ArrayList<>();
        List<RankEntry> below = new ArrayList<>();

        long currentRank = selfRank - (range.size() / 2);

        for (ZSetOperations.TypedTuple<String> tuple : range) {
            String userId = tuple.getValue();
            long points = tuple.getScore().longValue();

            RankEntry entry = RankEntry.builder()
                    .userId(userId)
                    .rank(currentRank)
                    .rewardPoints(points)
                    .build();

            if (currentRank < selfRank) {
                above.add(entry);
            } else if (currentRank > selfRank) {
                below.add(entry);
            } else {
                self = entry;
            }
            currentRank++;
        }

        return UserRankResponse.builder()
                .userId(self.getUserId())
                .rank(self.getRank())
                .rewardPoints(self.getRewardPoints())
                .neighbors(
                        NeighborRanks.builder()
                                .above(above)
                                .below(below)
                                .build()
                )
                .found(true)
                .build();
    }


    public static UserRankResponse found(
            String userId,
            long rank,
            long rewardPoints,
            NeighborRanks neighbors
    ) {
        return UserRankResponse.builder()
                .userId(userId)
                .rank(rank)
                .rewardPoints(rewardPoints)
                .neighbors(neighbors)
                .found(true)
                .build();
    }
}
