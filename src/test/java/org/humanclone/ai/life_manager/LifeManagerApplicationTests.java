package org.humanclone.ai.life_manager;

import org.humanclone.ai.life_manager.telegram.domain.TelegramBotApiPort;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class LifeManagerApplicationTests {

	@MockitoBean
	TelegramBotApiPort telegramBotApiPort;

	@Test
	void contextLoads() {
	}

}
