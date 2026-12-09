package ru.assetflow.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "gigachat")
public class GigaChatProperties {

    private String authKey;

    private String scope;


}
