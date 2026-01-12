package com.zee5.reward_leaderboard.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NeighborRanks {

    private List<RankEntry> above;
    private List<RankEntry> below;
}
