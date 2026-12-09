package ru.assetflow.service.ai;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.assetflow.dto.ai.GigaChatTokenResponse;

import java.time.Instant;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@Slf4j
@ExtendWith(MockitoExtension.class)
 class GigaChatTokenProviderTest {

    @Mock
    private GigaChatAuthService authService;

    @InjectMocks
    private GigaChatTokenProvider tokenProvider;

    @Test
    void shouldReuseCachedToken() {

        String expectedToken = "test-access-token";

        long expiresAt = Instant.now()
                .plusSeconds(1800)
                .toEpochMilli();

        GigaChatTokenResponse response =
                new GigaChatTokenResponse(expectedToken, expiresAt);

        when(authService.getToken()).thenReturn(response);


        String firstToken = tokenProvider.getAccessToken();


        String secondToken = tokenProvider.getAccessToken();

        assertEquals(expectedToken, firstToken);
        log.info("Токен получен. Используется впервые.");
        assertEquals(expectedToken, secondToken);
        log.info("Токен использован повторно из кеша.");
        // OAuth должен быть вызван только один раз
        verify(authService, times(1)).getToken();
    }

}
