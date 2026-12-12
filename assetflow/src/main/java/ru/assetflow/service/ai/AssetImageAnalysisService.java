package ru.assetflow.service.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.assetflow.dto.ai.AssetImageAnalysisResponse;
import ru.assetflow.service.s3.S3StorageService;

import java.nio.file.Path;

@Service
@RequiredArgsConstructor
public class AssetImageAnalysisService {
    private final GigaChatFileService gigaChatFileService;
    private final GigaChatService gigaChatService;
    private final S3StorageService s3StorageService;

    public AssetImageAnalysisResponse analyze(Path imagePath) {

        String fileId = gigaChatFileService
                .uploadFile(imagePath)
                .id();

        return gigaChatService.analyzeImage(fileId);
    }
    public AssetImageAnalysisResponse analyze(String imageKey) {

        if (imageKey == null || imageKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Не указан ключ фотографии в S3"
            );
        }

        // Получается фотография из S3
        byte[] imageBytes = s3StorageService.download(imageKey);

        // Получается имя файла из ключа
        String filename = imageKey.substring(
                imageKey.lastIndexOf("/") + 1
        );

        // Определяется MIME-тип фотографии
        String contentType = getContentType(filename);

        // Загружается фотография в GigaChat
        String fileId = gigaChatFileService
                .uploadFile(imageBytes, filename, contentType)
                .id();

        // Передаётся файл на распознавание
        return gigaChatService.analyzeImage(fileId);
    }
    private String getContentType(String filename) {

        String extension = filename.substring(
                filename.lastIndexOf(".") + 1
        ).toLowerCase();

        return switch (extension) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            case "tif", "tiff" -> "image/tiff";
            default -> throw new IllegalArgumentException(
                    "Неподдерживаемый формат изображения: " + extension
            );
        };
    }

}

