package ru.assetflow.service.ai;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.assetflow.dto.ai.GigaChatFileResponse;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Slf4j
public class GigaChatFileServiceTest {
    @Autowired
    private GigaChatFileService fileService;
    @Autowired
    private GigaChatService gigaChatService;

    @Test
    void shouldUploadImageToGigaChat() throws Exception {

        Path imagePath = Path.of(
                "src/main/resources/images/sumitomo-nameplate.png"
        );

        GigaChatFileResponse response =
                fileService.uploadFile(imagePath);

        assertNotNull(response);
        assertNotNull(response.id());
        assertFalse(response.id().isBlank());

        log.info("Фотография загружена. File ID: {}", response.id());
    }

}
