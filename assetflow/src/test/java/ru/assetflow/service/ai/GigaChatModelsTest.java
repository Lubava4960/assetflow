package ru.assetflow.service.ai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class GigaChatModelsTest {
    @Autowired
    private GigaChatTokenProvider tokenProvider;

    @Autowired
    private RestClient.Builder restClientBuilder;

    @Test
    void shouldShowAvailableModels() {

        String token = tokenProvider.getAccessToken();

        String response = restClientBuilder.build()
                .get()
                .uri("https://api.giga.chat/v1/models")
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + token
                )
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);

        System.out.println("Доступные модели GigaChat:");
        System.out.println(response);

        assertNotNull(response);
    }
}
