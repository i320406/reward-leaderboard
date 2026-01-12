package com.zee5.reward_leaderboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;


@SpringBootApplication
@ConfigurationPropertiesScan
public class RewardLeaderboardApplication {

	public static void main(String[] args) {
		SpringApplication.run(RewardLeaderboardApplication.class, args);
	}

}
