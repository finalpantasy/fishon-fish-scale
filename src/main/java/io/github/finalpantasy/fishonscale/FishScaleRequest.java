package io.github.finalpantasy.fishonscale;

import java.util.List;

public record FishScaleRequest(
        String carrierId,
        double customModelData,
        String itemModelId,
        String hoverName,
        List<String> loreLines,
        String itemDataFish,
        Double itemDataLengthIn,
        Double itemDataWeightLb) {
    public FishScaleRequest {
        carrierId = carrierId == null ? "" : carrierId;
        itemModelId = itemModelId == null ? "" : itemModelId;
        hoverName = hoverName == null ? "" : hoverName;
        loreLines = loreLines == null ? List.of() : List.copyOf(loreLines);
        itemDataFish = itemDataFish == null ? "" : itemDataFish;
    }

    public FishScaleRequest(
            String carrierId,
            double customModelData,
            String itemModelId,
            String hoverName,
            List<String> loreLines) {
        this(carrierId, customModelData, itemModelId, hoverName, loreLines, "", null, null);
    }
}
