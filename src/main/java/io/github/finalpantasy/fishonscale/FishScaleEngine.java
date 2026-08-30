package io.github.finalpantasy.fishonscale;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.finalpantasy.fishonscale.FishScaleCatalog.Profile;

public final class FishScaleEngine {
    private static final double INCHES_TO_BLOCKS = 0.0254;
    private static final Pattern FEET_AND_INCHES = Pattern.compile(
            "(?i)(\\d+(?:\\.\\d+)?)\\s*(?:ft|feet|foot|'|′)\\s*(?:(\\d+(?:\\.\\d+)?)\\s*(?:in|inch|inches|\"|″))?");
    private static final Pattern INCHES = Pattern.compile(
            "(?i)(\\d+(?:\\.\\d+)?)\\s*(?:in|inch|inches|\"|″)");
    private static final Pattern CENTIMETERS = Pattern.compile(
            "(?i)(\\d+(?:\\.\\d+)?)\\s*(?:cm|centimeter|centimeters)");
    private static final Pattern METERS = Pattern.compile(
            "(?i)(\\d+(?:\\.\\d+)?)\\s*(?:m|meter|meters)\\b");
    private static final Pattern POUNDS = Pattern.compile(
            "(?i)(\\d+(?:\\.\\d+)?)\\s*(?:lb|lbs|pound|pounds)\\b");
    private static final Pattern FISH_MODEL = Pattern.compile(
            "(?i)(?:minecraft:)?item/fish/[^/\\s]+/([a-z0-9_]+)");

    private static final FishScaleCatalog CATALOG = FishScaleCatalog.instance();

    private FishScaleEngine() {}

    public static boolean isFishCandidate(String carrierId, double customModelData) {
        if (carrierId == null) return false;
        int modelNumber = (int) Math.rint(customModelData);
        return Math.abs(customModelData - modelNumber) < 0.001
                && CATALOG.byRoute(carrierId, modelNumber) != null;
    }

    public static FishScaleDecision resolve(FishScaleRequest request, FishScaleContext context) {
        Optional<Profile> identified = identify(request);
        if (identified.isEmpty()) return FishScaleDecision.identity();

        Profile profile = identified.get();
        Measurement measurement = measurement(request, profile);
        double contextualScale = measurement.lengthIn() > 0.0
                ? physicalScale(measurement.lengthIn(), profile.spriteSpanBlocks(), context)
                : 1.0;
        return new FishScaleDecision(
                true,
                profile.slug(),
                measurement.lengthIn(),
                measurement.source(),
                contextualScale);
    }

    private static Optional<Profile> identify(FishScaleRequest request) {
        Optional<String> routedSlug = routedSlug(request.itemModelId(), request.loreLines());
        if (routedSlug.isPresent()) {
            Profile routed = CATALOG.byId(routedSlug.get());
            if (routed != null) return Optional.of(routed);
        }

        int modelNumber = (int) Math.rint(request.customModelData());
        if (Math.abs(request.customModelData() - modelNumber) < 0.001) {
            Profile byModelData = CATALOG.byRoute(request.carrierId(), modelNumber);
            if (byModelData != null) return Optional.of(byModelData);
        }

        Profile byItemData = CATALOG.byDisplayName(request.itemDataFish());
        if (byItemData != null) return Optional.of(byItemData);

        return Optional.ofNullable(CATALOG.byDisplayName(request.hoverName()));
    }

    private static Optional<String> routedSlug(String itemModelId, List<String> loreLines) {
        Matcher direct = FISH_MODEL.matcher(itemModelId);
        if (direct.find()) return Optional.of(direct.group(1).toLowerCase(Locale.ROOT));
        for (String line : loreLines) {
            Matcher lore = FISH_MODEL.matcher(line);
            if (lore.find()) return Optional.of(lore.group(1).toLowerCase(Locale.ROOT));
        }
        return Optional.empty();
    }

    private static Measurement measurement(FishScaleRequest request, Profile profile) {
        OptionalDouble itemDataLength = positive(request.itemDataLengthIn());
        if (itemDataLength.isPresent()) {
            return new Measurement(
                    clamp(0.5, 2000.0, itemDataLength.getAsDouble()),
                    FishScaleSource.ITEM_DATA_LENGTH);
        }

        OptionalDouble length = parseLength(request.loreLines());
        if (length.isPresent()) {
            return new Measurement(clamp(0.5, 2000.0, length.getAsDouble()), FishScaleSource.LORE_LENGTH);
        }

        OptionalDouble itemDataWeight = positive(request.itemDataWeightLb());
        OptionalDouble weight = itemDataWeight.isPresent()
                ? itemDataWeight
                : parseWeight(request.loreLines());
        if (weight.isPresent()
                && profile.referenceLengthIn() != null
                && profile.maximumWeightLb() != null
                && profile.maximumWeightLb() > 0.0) {
            double ratio = clamp(0.0001, 1.953125, weight.getAsDouble() / profile.maximumWeightLb());
            return new Measurement(profile.referenceLengthIn() * Math.cbrt(ratio), FishScaleSource.WEIGHT_ESTIMATE);
        }

        Double fallbackLength = profile.fallbackLengthIn();
        return fallbackLength == null
                ? new Measurement(0.0, FishScaleSource.NONE)
                : new Measurement(fallbackLength, FishScaleSource.PROFILE_FALLBACK);
    }

    private static OptionalDouble parseLength(List<String> loreLines) {
        for (String original : loreLines) {
            String line = original == null ? "" : original;
            Matcher feet = FEET_AND_INCHES.matcher(line);
            if (feet.find()) {
                double inches = Double.parseDouble(feet.group(1)) * 12.0;
                if (feet.group(2) != null) inches += Double.parseDouble(feet.group(2));
                return positive(inches);
            }
            Matcher centimeters = CENTIMETERS.matcher(line);
            if (centimeters.find()) return positive(Double.parseDouble(centimeters.group(1)) / 2.54);
            Matcher meters = METERS.matcher(line);
            if (meters.find()) return positive(Double.parseDouble(meters.group(1)) * 39.3700787402);
            Matcher inches = INCHES.matcher(line);
            if (inches.find()) return positive(Double.parseDouble(inches.group(1)));
        }
        return OptionalDouble.empty();
    }

    private static OptionalDouble parseWeight(List<String> loreLines) {
        for (String original : loreLines) {
            String line = original == null ? "" : original;
            Matcher pounds = POUNDS.matcher(line);
            if (pounds.find()) return positive(Double.parseDouble(pounds.group(1)));
        }
        return OptionalDouble.empty();
    }

    private static OptionalDouble positive(double value) {
        return Double.isFinite(value) && value > 0.0 ? OptionalDouble.of(value) : OptionalDouble.empty();
    }

    private static OptionalDouble positive(Double value) {
        return value == null ? OptionalDouble.empty() : positive(value.doubleValue());
    }

    private static double physicalScale(double lengthIn, double spriteSpanBlocks, FishScaleContext context) {
        double builtInModelScale = switch (context) {
            case GUI, OTHER -> 0.0;
            case GROUND -> 0.5;
            case THIRD_PERSON -> 0.55;
            case FIRST_PERSON -> 0.68;
            case FIXED, ON_SHELF -> 1.0;
        };
        if (builtInModelScale == 0.0) return 1.0;

        double requestedLengthBlocks = lengthIn * INCHES_TO_BLOCKS;
        return clamp(0.05, 64.0, requestedLengthBlocks / (spriteSpanBlocks * builtInModelScale));
    }

    private static double clamp(double minimum, double maximum, double value) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private record Measurement(double lengthIn, FishScaleSource source) {}
}
