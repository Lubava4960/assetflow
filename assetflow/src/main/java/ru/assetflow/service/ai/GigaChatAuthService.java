package ru.assetflow.service.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import ru.assetflow.config.GigaChatProperties;
import ru.assetflow.dto.ai.GigaChatTokenResponse;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GigaChatAuthService {
    private static final String TOKEN_URL =
            "https://ngw.devices.sberbank.ru:9443/api/v2/oauth";

    private final RestClient.Builder restClientBuilder;
    private final GigaChatProperties properties;

    public GigaChatTokenResponse getToken() {

        MultiValueMap<String, String> formData =
                new LinkedMultiValueMap<>();

        formData.add("scope", properties.getScope());

        return restClientBuilder.build()
                .post()
                .uri(TOKEN_URL)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .accept(MediaType.APPLICATION_JSON)
                .header("RqUID", UUID.randomUUID().toString())
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Basic " + properties.getAuthKey()
                )
                .body(formData)
                .retrieve()
                .body(GigaChatTokenResponse.class);
    }
}
