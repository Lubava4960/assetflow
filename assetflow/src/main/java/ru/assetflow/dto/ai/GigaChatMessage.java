package ru.assetflow.dto.ai;

import java.util.List;

public record GigaChatMessage(
        String role,      // кто отправляет сообщение
        String content,  //текст сообщения
        List<String>attachments  //  список идентификаторов прикреплённых файлов
) {
    public GigaChatMessage(String role, String content) {
        this(role, content, null);
    }
}