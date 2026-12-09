package ru.assetflow.dto.ai;

import java.time.LocalDate;

public record AssetImageAnalysisResponse(
        String manufacturer,
        String model,
        String serialNumber,
        String passportNumber,
        LocalDate passportDate,
        String technicalDescription,
        String okofCode,
        Integer taxDepreciationGroup
) {}