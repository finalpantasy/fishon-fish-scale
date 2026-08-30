package io.github.finalpantasy.fishonscale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

final class ModMetadataTest {
    @Test
    void remainsClientOnlyAndDeclaresBothRenderMixins() throws Exception {
        JsonObject metadata;
        try (var input = getClass().getResourceAsStream("/fabric.mod.json")) {
            metadata = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        }

        assertEquals("client", metadata.get("environment").getAsString());
        assertEquals(
                ">=0.141.6+1.21.11",
                metadata.getAsJsonObject("depends").get("fabric-api").getAsString());
        assertTrue(metadata.getAsJsonArray("mixins").toString().contains("fishon-fish-scale.client.mixins.json"));

        JsonObject mixins;
        try (var input = getClass().getResourceAsStream("/fishon-fish-scale.client.mixins.json")) {
            mixins = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        }
        assertTrue(mixins.getAsJsonArray("client").toString().contains("ItemModelResolverMixin"));
        assertTrue(mixins.getAsJsonArray("client").toString().contains("ItemStackRenderStateMixin"));
    }
}
