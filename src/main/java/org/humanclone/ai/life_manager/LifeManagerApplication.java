package org.humanclone.ai.life_manager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LifeManagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(LifeManagerApplication.class, args);
	}

}
