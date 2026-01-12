package com.zee5.reward_leaderboard.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LeaderboardEntry {
    private int rank;
    private String userId;
    private long rewardPoints;
}
