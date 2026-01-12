package com.zee5.reward_leaderboard.controller;


import com.zee5.reward_leaderboard.model.LeaderboardEntry;
import com.zee5.reward_leaderboard.model.UserRankResponse;
import com.zee5.reward_leaderboard.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping("/top")
    public List<LeaderboardEntry> topK(@RequestParam(defaultValue = "100") int k) {
        return leaderboardService.getTopK(k);
    }

    @GetMapping("/users/{userId}")
    public UserRankResponse userRank(@PathVariable String userId,
                                     @RequestParam(defaultValue = "2") int neighbors) {
        return leaderboardService.getUserRank(userId, neighbors);
    }

    /*@GetMapping("/context/{userId}")
    public List<LeaderboardEntry> getUserContext(
            @PathVariable String userId) {
        return leaderboardService.getUserContext(userId);
    }*/
}
