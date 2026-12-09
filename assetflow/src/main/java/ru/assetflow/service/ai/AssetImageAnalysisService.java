package ru.assetflow.service.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.assetflow.dto.ai.AssetImageAnalysisResponse;

import java.nio.file.Path;

@Service
@RequiredArgsConstructor
public class AssetImageAnalysisService {
    private final GigaChatFileService gigaChatFileService;
    private final GigaChatService gigaChatService;
    public AssetImageAnalysisResponse analyze(Path imagePath) {

        String fileId = gigaChatFileService
                .uploadFile(imagePath)
                .id();

        return gigaChatService.analyzeImage(fileId);
    }

}

