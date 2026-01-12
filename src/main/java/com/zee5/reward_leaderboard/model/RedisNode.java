package com.zee5.reward_leaderboard.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RedisNode {

    private final String id;
    private final String host;
    private final int port;
}
