package ru.assetflow.dto.ai;

import java.util.List;

public record GigaChatResponse(
        List<GigaChatChoice> choices //список вариантов ответа, которые вернула модель
) {
}
