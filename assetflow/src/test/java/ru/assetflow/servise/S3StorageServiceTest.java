package ru.assetflow.servise;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.assetflow.service.s3.S3StorageService;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class S3StorageServiceTest {
    @Autowired
    private S3StorageService s3StorageService;

    @Test
    void shouldUploadImageToS3() throws Exception {

        Path imagePath = Path.of(
                "src/main/resources/images/sumitomo-nameplate.png"
        );

        byte[] image = java.nio.file.Files.readAllBytes(imagePath);

        String key = s3StorageService.upload(
                image,
                "sumitomo-nameplate.png",
                "image/png"
        );

        assertNotNull(key);

        System.out.println("Фотография загружена в S3.");
        System.out.println("Ключ объекта: " + key);
    }
}
