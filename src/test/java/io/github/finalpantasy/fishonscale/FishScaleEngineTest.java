package io.github.finalpantasy.fishonscale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

final class FishScaleEngineTest {
    @Test
    void identifiesPrototypeFishFromCarrierAndCustomModelData() {
        assertEquals("bluegill", decision("minecraft:cod", 1, List.of()).speciesSlug());
        assertEquals("commonremora", decision("minecraft:dried_kelp", 343, List.of()).speciesSlug());
        assertEquals("greenlandshark", decision("minecraft:gold_ingot", 365, List.of()).speciesSlug());
    }

    @Test
    void rejectsMatchingNumbersOnNonFishCarrierItems() {
        FishScaleDecision decision = FishScaleEngine.resolve(
                request("minecraft:diamond_sword", 365, List.of()), FishScaleContext.GROUND);

        assertFalse(decision.identified());
        assertEquals(1.0, decision.scale(), 0.0001);
    }

    @Test
    void exposesAZeroAllocationCandidateGateForTheFullFishCatalog() {
        assertTrue(FishScaleEngine.isFishCandidate("minecraft:cod", 1));
        assertTrue(FishScaleEngine.isFishCandidate("minecraft:dried_kelp", 343));
        assertTrue(FishScaleEngine.isFishCandidate("minecraft:cod", 59));
        assertFalse(FishScaleEngine.isFishCandidate("minecraft:diamond_sword", 343));
        assertFalse(FishScaleEngine.isFishCandidate("minecraft:cod", 999));
    }

    @Test
    void identifiesAndTrueScalesFishBeyondTheOriginalThreeSpecies() {
        FishScaleDecision bullShark = decision(
                "minecraft:cod", 59, List.of("Weight: 210 lb", "Length: 84 in"));

        assertTrue(bullShark.identified());
        assertEquals("bullshark", bullShark.speciesSlug());
        assertEquals(84.0, bullShark.effectiveLengthIn(), 0.001);
        assertEquals(FishScaleSource.LORE_LENGTH, bullShark.source());
        assertTrue(bullShark.scale() > 2.0);
    }

    @Test
    void parsesIndividualLengthFromCommonLoreFormats() {
        FishScaleDecision inches = decision("minecraft:cod", 1, List.of("Length: 22.5 inches"));
        FishScaleDecision feetAndInches = decision("minecraft:cod", 1, List.of("Size · 2 ft 4 in"));
        FishScaleDecision metric = decision("minecraft:cod", 1, List.of("Length: 80 cm"));
        FishScaleDecision compactFishOnStyle = decision(
                "minecraft:cod", 1, List.of("2.5 lbs  •  18.75 in"));
        FishScaleDecision typographicInches = decision(
                "minecraft:cod", 1, List.of("Caught size: 19.25″"));

        assertEquals(22.5, inches.effectiveLengthIn(), 0.001);
        assertEquals(28.0, feetAndInches.effectiveLengthIn(), 0.001);
        assertEquals(31.496, metric.effectiveLengthIn(), 0.01);
        assertEquals(18.75, compactFishOnStyle.effectiveLengthIn(), 0.001);
        assertEquals(19.25, typographicInches.effectiveLengthIn(), 0.001);
        assertEquals(FishScaleSource.LORE_LENGTH, inches.source());
    }

    @Test
    void explicitLengthWinsWhenWeightAndLengthAreBothPresent() {
        FishScaleDecision decision = decision(
                "minecraft:cod", 1, List.of("Weight: 2.5 lb", "Length: 12.25 in"));

        assertEquals(12.25, decision.effectiveLengthIn(), 0.001);
        assertEquals(FishScaleSource.LORE_LENGTH, decision.source());
    }

    @Test
    void authoritativeItemDataLengthWinsOverConflictingLore() {
        FishScaleRequest request = new FishScaleRequest(
                "minecraft:cod",
                1,
                null,
                "Bluegill",
                List.of("Length: 10 in", "Weight: 1 lb"),
                "Bluegill",
                47.25,
                9.5);

        FishScaleDecision decision = FishScaleEngine.resolve(request, FishScaleContext.GROUND);

        assertEquals("bluegill", decision.speciesSlug());
        assertEquals(47.25, decision.effectiveLengthIn(), 0.001);
        assertEquals(FishScaleSource.ITEM_DATA_LENGTH, decision.source());
    }

    @Test
    void authoritativeItemDataWeightCanEstimateLengthWhenLengthIsUnavailable() {
        FishScaleRequest request = new FishScaleRequest(
                "minecraft:cod",
                1,
                null,
                "",
                List.of(),
                "Bluegill",
                null,
                2.5);

        FishScaleDecision decision = FishScaleEngine.resolve(request, FishScaleContext.GROUND);

        assertEquals(16.0 * Math.cbrt(0.5), decision.effectiveLengthIn(), 0.001);
        assertEquals(FishScaleSource.WEIGHT_ESTIMATE, decision.source());
    }

    @Test
    void ignoresInvalidAuthoritativeMeasurementsAndFallsBackSafely() {
        FishScaleRequest request = new FishScaleRequest(
                "minecraft:cod",
                1,
                null,
                "Bluegill",
                List.of("Length: 18 in"),
                "Bluegill",
                -25.0,
                Double.NaN);

        FishScaleDecision decision = FishScaleEngine.resolve(request, FishScaleContext.GROUND);

        assertEquals(18.0, decision.effectiveLengthIn(), 0.001);
        assertEquals(FishScaleSource.LORE_LENGTH, decision.source());
    }

    @Test
    void estimatesLengthFromWeightOnlyWhenSpeciesHasPublishedReferenceData() {
        FishScaleDecision bluegill = decision("minecraft:cod", 1, List.of("Weight: 2.5 lb"));
        FishScaleDecision shark = decision("minecraft:cod", 365, List.of("Weight: 800 lb"));

        assertEquals(FishScaleSource.WEIGHT_ESTIMATE, bluegill.source());
        assertEquals(16.0 * Math.cbrt(0.5), bluegill.effectiveLengthIn(), 0.001);
        assertEquals(FishScaleSource.PROFILE_FALLBACK, shark.source());
    }

    @Test
    void preservesFullSizeReadableInventoryIcons() {
        for (int cmd : new int[] {1, 343, 365}) {
            FishScaleDecision decision = FishScaleEngine.resolve(
                    request("minecraft:cod", cmd, List.of("Length: 240 inches")), FishScaleContext.GUI);
            assertEquals(1.0, decision.scale(), 0.0001);
        }
    }

    @Test
    void convertsCaughtLengthToRealMinecraftMetersUsingMeasuredSpriteSpan() {
        double bluegill = decision("minecraft:cod", 1, List.of()).scale();
        double remora = decision("minecraft:cod", 343, List.of()).scale();
        double shark = decision("minecraft:cod", 365, List.of()).scale();

        assertEquals((16.0 * 0.0254) / (1.128142 * 0.5), bluegill, 0.001);
        assertEquals((34.0 * 0.0254) / (1.170338 * 0.5), remora, 0.001);
        assertEquals((240.0 * 0.0254) / (1.175204 * 0.5), shark, 0.001);
        assertTrue(remora > bluegill);
        assertTrue(shark > remora * 6.5);
    }

    @Test
    void preservesTrueScaleInFirstPersonInsteadOfSilentlyCappingLargeFish() {
        FishScaleRequest bluegill = request("minecraft:cod", 1, List.of());
        FishScaleRequest shark = request("minecraft:cod", 365, List.of());
        double blueFirstPerson = FishScaleEngine.resolve(bluegill, FishScaleContext.FIRST_PERSON).scale();
        double sharkFirstPerson = FishScaleEngine.resolve(shark, FishScaleContext.FIRST_PERSON).scale();

        assertTrue(sharkFirstPerson > blueFirstPerson);
        assertEquals((16.0 * 0.0254) / (1.128142 * 0.68), blueFirstPerson, 0.001);
        assertEquals((240.0 * 0.0254) / (1.175204 * 0.68), sharkFirstPerson, 0.001);
        assertTrue(sharkFirstPerson > 7.0);
    }

    @Test
    void compensatesForEachMinecraftDisplayContextsBuiltInModelScale() {
        FishScaleRequest shark = request("minecraft:cod", 365, List.of());
        double ground = FishScaleEngine.resolve(shark, FishScaleContext.GROUND).scale();
        double fixed = FishScaleEngine.resolve(shark, FishScaleContext.FIXED).scale();
        double thirdPerson = FishScaleEngine.resolve(shark, FishScaleContext.THIRD_PERSON).scale();

        assertEquals(fixed * 2.0, ground, 0.001);
        assertEquals(fixed / 0.55, thirdPerson, 0.001);
        assertEquals(1.0, FishScaleEngine.resolve(shark, FishScaleContext.GUI).scale(), 0.0001);
    }

    private static FishScaleDecision decision(String carrier, double customModelData, List<String> lore) {
        return FishScaleEngine.resolve(request(carrier, customModelData, lore), FishScaleContext.GROUND);
    }

    private static FishScaleRequest request(String carrier, double customModelData, List<String> lore) {
        return new FishScaleRequest(carrier, customModelData, null, "", lore);
    }
}
