package org.mike.matcha;

import org.mike.matcha.game.GameLoop;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@SpringBootApplication
public class MatchaApplication {
	private final GameLoop gameLoop;

	public MatchaApplication(GameLoop gameLoop) {
		this.gameLoop = gameLoop;
	}

	public static void main(String[] args) {
		SpringApplication.run(MatchaApplication.class, args);
	}

	@PostConstruct
	public void startGameLoop() {
		gameLoop.start();
	}

	@PreDestroy
	public void stopGameLoop() {
		gameLoop.stop();
	}
}
