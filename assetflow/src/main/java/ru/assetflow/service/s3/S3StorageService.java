package ru.assetflow.service.s3;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.assetflow.config.S3Properties;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class S3StorageService {
    private final S3Client s3Client;
    private final S3Properties properties;

    public String upload(byte[] file, String originalFilename, String contentType) {

        String extension = getExtension(originalFilename);

        String key = "assets/" + UUID.randomUUID() + extension;

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(properties.getBucket())
                .key(key)
                .contentType(contentType)
                .build();

        s3Client.putObject(request, RequestBody.fromBytes(file));

        return key;
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }

        String extension = filename.substring(filename.lastIndexOf(".")).toLowerCase();

        if (extension.equals(".jpg")
                || extension.equals(".jpeg")
                || extension.equals(".png")) {
            return extension;
        }

        throw new IllegalArgumentException("Неподдерживаемый формат изображения");
    }


}
