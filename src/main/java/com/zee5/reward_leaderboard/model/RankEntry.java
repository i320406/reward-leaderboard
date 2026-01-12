package com.zee5.reward_leaderboard.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RankEntry {
    private String userId;
    private Long rank;          // 1-based
    private Long rewardPoints;
}
