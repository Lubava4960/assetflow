package ru.assetflow.dto.ai;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AssetImageAnalysisResponse(
        String assetName,
        BigDecimal initialCost,
        LocalDate acquisitionDate,
        String manufacturer,
        String model,
        String serialNumber,
        String passportNumber,
        LocalDate passportDate,
        String technicalDescription,
        String okofCode,
        Integer taxDepreciationGroup,
        Integer accountingUsefulLifeMonths

) {}