package ru.assetflow.service.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.assetflow.dto.ai.GigaChatTokenResponse;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class GigaChatTokenProvider {

    private final GigaChatAuthService authService;

    private String accessToken;
    private Instant expiresAt;

    public synchronized String getAccessToken() {

        // Проверяем, есть ли действующий токен
        if (accessToken == null
                || expiresAt == null
                || !Instant.now().isBefore(expiresAt.minusSeconds(60))) {

            // Если токена нет или он скоро истечёт — получаем новый
            var response = authService.getToken();

            if (response == null
                    || response.accessToken() == null
                    || response.accessToken().isBlank()) {
                throw new IllegalStateException(
                        "Не удалось получить токен GigaChat"
                );
            }

            accessToken = response.accessToken();

            // Поддерживаем оба формата Unix timestamp:
            // секунды и миллисекунды
            long timestamp = response.expiresAt();

            expiresAt = timestamp > 100_000_000_000L
                    ? Instant.ofEpochMilli(timestamp)
                    : Instant.ofEpochSecond(timestamp);
        }

        return accessToken;
    }
}
