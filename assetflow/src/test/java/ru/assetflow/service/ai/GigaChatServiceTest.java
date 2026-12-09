package ru.assetflow.service.ai;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;


@Slf4j
@SpringBootTest
public class GigaChatServiceTest {
    @Autowired
    private GigaChatService gigaChatService;
    @Test
    void shouldReceiveAnswerFromGigaChat() {

        String answer = gigaChatService.sendMessage(
                "Привет! Расскажи, чем ты можешь помочь в учете основных средств."
        );

        assertNotNull(answer, "Ответ не должен быть null");
        assertFalse(answer.isBlank(), "Ответ не должен быть пустым");

        log.info("Ответ GigaChat: {}", answer);
    }


}
