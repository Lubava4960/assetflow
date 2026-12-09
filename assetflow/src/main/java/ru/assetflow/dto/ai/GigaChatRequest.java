package ru.assetflow.dto.ai;

import java.util.List;

public record GigaChatRequest(
        String model,  //название модели GigaChat
        List<GigaChatMessage> messages  //список сообщений, которые передаются модели
) {
}
