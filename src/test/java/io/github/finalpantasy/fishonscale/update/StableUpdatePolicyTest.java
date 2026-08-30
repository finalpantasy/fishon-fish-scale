package io.github.finalpantasy.fishonscale.update;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

final class StableUpdatePolicyTest {
    private static final String OWNER = "finalpantasy";
    private static final String REPOSITORY = "fishon-fish-scale";

    @Test
    void returnsTrustedNewerStableRelease() {
        Optional<AvailableUpdate> result = StableUpdatePolicy.find(
                "0.2.0",
                release("v0.3.0", trustedUrl("v0.3.0"), false, false),
                OWNER,
                REPOSITORY);

        AvailableUpdate update = result.orElseThrow();
        assertEquals("0.2.0", update.installedVersion());
        assertEquals("0.3.0", update.availableVersion());
        assertEquals(trustedUrl("v0.3.0"), update.releaseUri().toString());
    }

    @Test
    void rejectsEqualAndOlderReleasesIncludingEquivalentTrailingZeroes() {
        assertTrue(find("0.2.0", "0.2.0").isEmpty());
        assertTrue(find("0.2.0", "0.1.9").isEmpty());
        assertTrue(find("0.2.0.0", "0.2").isEmpty());
    }

    @Test
    void comparesArbitrarilyLargeNumericSegmentsWithoutOverflow() {
        assertEquals(
                "999999999999999999999999.0",
                find("2.0.0", "999999999999999999999999.0")
                        .orElseThrow()
                        .availableVersion());
    }

    @Test
    void rejectsPrereleasesAndDrafts() {
        assertTrue(StableUpdatePolicy.find(
                        "0.2.0", release("0.3.0", trustedUrl("v0.3.0"), true, false), OWNER, REPOSITORY)
                .isEmpty());
        assertTrue(StableUpdatePolicy.find(
                        "0.2.0", release("0.3.0", trustedUrl("v0.3.0"), false, true), OWNER, REPOSITORY)
                .isEmpty());
    }

    @Test
    void rejectsMalformedPayloadsVersionsAndMissingFields() {
        assertTrue(StableUpdatePolicy.find("0.2.0", "not-json", OWNER, REPOSITORY).isEmpty());
        assertTrue(StableUpdatePolicy.find("0.2.0", "{}", OWNER, REPOSITORY).isEmpty());
        assertTrue(find("0.2.0", "0.3.0-beta.1").isEmpty());
        assertTrue(find("not-a-version", "0.3.0").isEmpty());
        assertTrue(find("0.2.0", "vv0.3.0").isEmpty());
        assertTrue(StableUpdatePolicy.find("0.2.0", "x".repeat(65_537), OWNER, REPOSITORY).isEmpty());
    }

    @Test
    void rejectsUntrustedReleaseUrls() {
        assertTrue(StableUpdatePolicy.find(
                        "0.2.0",
                        release("0.3.0", "http://github.com/finalpantasy/fishon-fish-scale/releases/tag/v0.3.0", false, false),
                        OWNER,
                        REPOSITORY)
                .isEmpty());
        assertTrue(StableUpdatePolicy.find(
                        "0.2.0",
                        release("0.3.0", "https://example.com/finalpantasy/fishon-fish-scale/releases/tag/v0.3.0", false, false),
                        OWNER,
                        REPOSITORY)
                .isEmpty());
        assertTrue(StableUpdatePolicy.find(
                        "0.2.0",
                        release("0.3.0", "https://github.com/finalpantasy/other/releases/tag/v0.3.0", false, false),
                        OWNER,
                        REPOSITORY)
                .isEmpty());
        assertTrue(StableUpdatePolicy.find(
                        "0.2.0", release("0.3.0", trustedUrl("v0.3.0") + "?download=1", false, false), OWNER, REPOSITORY)
                .isEmpty());
    }

    private static Optional<AvailableUpdate> find(String installed, String available) {
        return StableUpdatePolicy.find(
                installed,
                release(available, trustedUrl("v" + available), false, false),
                OWNER,
                REPOSITORY);
    }

    private static String trustedUrl(String tag) {
        return "https://github.com/finalpantasy/fishon-fish-scale/releases/tag/" + tag;
    }

    private static String release(String version, String url, boolean prerelease, boolean draft) {
        return """
                {"tag_name":"%s","html_url":"%s","prerelease":%s,"draft":%s}
                """.formatted(version, url, prerelease, draft);
    }
}
