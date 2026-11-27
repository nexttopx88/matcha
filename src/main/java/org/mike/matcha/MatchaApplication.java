package org.mike.matcha;

import org.mike.matcha.game.MatchManager;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@SpringBootApplication
public class MatchaApplication {
	private final MatchManager matchManager;

	public MatchaApplication(MatchManager matchManager) {
		this.matchManager = matchManager;
	}

	public static void main(String[] args) {
		SpringApplication.run(MatchaApplication.class, args);
	}

	@PostConstruct
	public void startGameLoop() {
		matchManager.start();
	}

	@PreDestroy
	public void stopGameLoop() {
		matchManager.stop();
	}
}
