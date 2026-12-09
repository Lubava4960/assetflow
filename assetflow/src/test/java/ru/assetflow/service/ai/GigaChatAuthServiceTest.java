package ru.assetflow.service.ai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class GigaChatAuthServiceTest {
    @Autowired
    private GigaChatAuthService gigaChatAuthService;

    @Test
    void shouldReceiveAccessToken() {

        var response = gigaChatAuthService.getToken();

        assertNotNull(response, "Ответ от GigaChat не должен быть null");
        assertNotNull(response.accessToken(), "Токен не должен быть null");
        assertFalse(response.accessToken().isBlank(), "Токен не должен быть пустым");

    }
}