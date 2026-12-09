package ru.assetflow.service.ai;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.assetflow.dto.ai.GigaChatFileResponse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
public class GigaChatImageAnalysisTest {
    @Autowired
    private GigaChatFileService fileService;

    @Autowired
    private GigaChatService gigaChatService;

    @Test
    void shouldRecognizeNameplate() {

        Path imagePath = Path.of(
                "src/main/resources/images/sumitomo-nameplate.png"
        );

        GigaChatFileResponse fileResponse =
                fileService.uploadFile(imagePath);

        log.info("Фотография загружена");

        //передача идентификатора фотографии
        var result = gigaChatService.analyzeImage(
                fileResponse.id()
        );

        log.info("Результат распознавания:\n{}", result);

        assertNotNull(result);
        assertNotNull(result.manufacturer());
        assertFalse(result.manufacturer().isBlank());
    }
}
