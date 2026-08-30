package io.github.finalpantasy.fishonscale.update;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;
import org.junit.jupiter.api.Test;

final class UpdateNoticeTextTest {
    @Test
    void namesTheModBothVersionsAndTheAction() {
        AvailableUpdate update = new AvailableUpdate(
                "0.2.0",
                "0.3.0",
                URI.create("https://github.com/finalpantasy/fishon-fish-scale/releases/tag/v0.3.0"));

        assertEquals(
                "FishOn Fish Scale 0.3.0 is available (installed 0.2.0) — click to download",
                UpdateNoticeText.message("FishOn Fish Scale", update));
        assertEquals(
                "Open the FishOn Fish Scale GitHub release",
                UpdateNoticeText.hover("FishOn Fish Scale"));
    }
}
