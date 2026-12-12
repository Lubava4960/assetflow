package ru.assetflow.dto.ai;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GigaChatTokenResponse(

        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("expires_at")
        long expiresAt

) {

}