package ru.assetflow.service.ai;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import ru.assetflow.dto.ai.GigaChatFileResponse;

import java.nio.file.Path;

@Service
@RequiredArgsConstructor
@Slf4j
public class GigaChatFileService {
    private static final String FILES_URL =
            "https://api.giga.chat/v1/files";

    private final GigaChatTokenProvider tokenProvider;
    private final RestClient.Builder restClientBuilder;

    public GigaChatFileResponse uploadFile(Path filePath) {

        // Получаем токен
        String token = tokenProvider.getAccessToken();

        // Формируем multipart-запрос
        MultipartBodyBuilder bodyBuilder = new MultipartBodyBuilder();

        bodyBuilder.part("file", new FileSystemResource(filePath));
        bodyBuilder.part("purpose", "general");

        // Отправляем файл в GigaChat
        GigaChatFileResponse response = restClientBuilder.build()
                .post()
                .uri(FILES_URL)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + token
                )
                .body(bodyBuilder.build())
                .retrieve()
                .body(GigaChatFileResponse.class);

        if (response == null
                || response.id() == null
                || response.id().isBlank()) {
            throw new IllegalStateException(
                    "GigaChat не вернул идентификатор файла"
            );
        }

        log.info("Файл успешно загружен в GigaChat");

        return response;
    }

}
