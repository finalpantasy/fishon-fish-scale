package io.github.finalpantasy.fishonscale;

public record FishScaleDecision(
        boolean identified,
        String speciesSlug,
        double effectiveLengthIn,
        FishScaleSource source,
        double scale) {
    public static FishScaleDecision identity() {
        return new FishScaleDecision(false, "", 0.0, FishScaleSource.NONE, 1.0);
    }
}
