package io.github.finalpantasy.fishonscale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

final class GeneratedFishScaleProfilesTest {
    @Test
    void generatedCatalogCoversEveryOrdinaryFishRouteWithMeasuredSilhouettes() throws Exception {
        JsonObject root;
        try (var input = getClass().getResourceAsStream(
                "/assets/fishon_fish_scale/fish-scale-profiles.json")) {
            assertNotNull(input);
            root = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        }

        assertEquals(1, root.get("schemaVersion").getAsInt());
        JsonArray profiles = root.getAsJsonArray("profiles");
        JsonArray routes = root.getAsJsonArray("routes");
        assertTrue(profiles.size() >= 342);
        assertTrue(routes.size() >= 2411);

        Set<String> profileIds = new HashSet<>();
        Double kunimasuLength = null;
        for (var element : profiles) {
            JsonObject profile = element.getAsJsonObject();
            profileIds.add(profile.get("id").getAsString());
            if (profile.get("id").getAsString().equals("kunimasusalmon")) {
                kunimasuLength = profile.get("referenceLengthIn").getAsDouble();
            }
            double span = profile.get("spriteSpanBlocks").getAsDouble();
            assertTrue(span > 0.2 && span < 1.5, profile.get("id").getAsString());
        }
        assertTrue(profileIds.contains("bluegill"));
        assertTrue(profileIds.contains("commonremora"));
        assertTrue(profileIds.contains("greenlandshark"));
        assertEquals(9.0, kunimasuLength, 0.001);

        Set<String> routeKeys = new HashSet<>();
        for (var element : routes) {
            JsonObject route = element.getAsJsonObject();
            String key = route.get("carrier").getAsString() + "@" + route.get("model").getAsInt();
            assertTrue(routeKeys.add(key), "duplicate route " + key);
            assertTrue(profileIds.contains(route.get("profile").getAsString()));
        }
    }
}
