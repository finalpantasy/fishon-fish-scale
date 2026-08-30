package io.github.finalpantasy.fishonscale;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class FishScaleCatalog {
    private static final String RESOURCE = "/assets/fishon_fish_scale/fish-scale-profiles.json";
    private static final FishScaleCatalog INSTANCE = load();

    private final Map<String, Profile> profilesById;
    private final Map<String, Profile> profilesByName;
    private final Map<String, Map<Integer, Profile>> routesByCarrier;

    private FishScaleCatalog(RawCatalog raw) {
        if (raw == null || raw.schemaVersion != 1) {
            throw new IllegalStateException("Unsupported fish scale catalog schema");
        }
        Map<String, Profile> byId = new HashMap<>();
        Map<String, Profile> byName = new HashMap<>();
        for (RawProfile row : raw.profiles) {
            if (row.id == null || row.id.isBlank() || row.spriteSpanBlocks <= 0.0) {
                throw new IllegalStateException("Invalid fish scale profile: " + row.id);
            }
            Profile profile = new Profile(
                    row.id,
                    row.displayName,
                    row.referenceLengthIn,
                    row.previewLengthIn,
                    row.maximumWeightLb,
                    row.spriteSpanBlocks);
            if (byId.put(row.id, profile) != null) {
                throw new IllegalStateException("Duplicate fish scale profile: " + row.id);
            }
            byName.put(normalize(row.displayName), profile);
        }

        Map<String, Map<Integer, Profile>> byCarrier = new HashMap<>();
        for (RawRoute row : raw.routes) {
            Profile profile = byId.get(row.profile);
            if (profile == null) throw new IllegalStateException("Unknown route profile: " + row.profile);
            Profile duplicate = byCarrier
                    .computeIfAbsent(row.carrier, ignored -> new HashMap<>())
                    .put(row.model, profile);
            if (duplicate != null) {
                throw new IllegalStateException("Duplicate fish route: " + row.carrier + "@" + row.model);
            }
        }

        profilesById = Map.copyOf(byId);
        profilesByName = Map.copyOf(byName);
        Map<String, Map<Integer, Profile>> frozenRoutes = new HashMap<>();
        byCarrier.forEach((carrier, routes) -> frozenRoutes.put(carrier, Map.copyOf(routes)));
        routesByCarrier = Map.copyOf(frozenRoutes);
    }

    static FishScaleCatalog instance() {
        return INSTANCE;
    }

    Profile byRoute(String carrier, int model) {
        Map<Integer, Profile> routes = routesByCarrier.get(carrier.toLowerCase(Locale.ROOT));
        return routes == null ? null : routes.get(model);
    }

    Profile byId(String id) {
        return profilesById.get(id.toLowerCase(Locale.ROOT));
    }

    Profile byDisplayName(String displayName) {
        return profilesByName.get(normalize(displayName));
    }

    private static FishScaleCatalog load() {
        try (InputStream input = FishScaleCatalog.class.getResourceAsStream(RESOURCE)) {
            if (input == null) throw new IllegalStateException("Missing fish scale catalog: " + RESOURCE);
            RawCatalog raw = new Gson().fromJson(
                    new InputStreamReader(input, StandardCharsets.UTF_8), RawCatalog.class);
            return new FishScaleCatalog(raw);
        } catch (IOException error) {
            throw new IllegalStateException("Could not load fish scale catalog", error);
        }
    }

    private static String normalize(String value) {
        if (value == null) return "";
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    record Profile(
            String slug,
            String displayName,
            Double referenceLengthIn,
            Double previewLengthIn,
            Double maximumWeightLb,
            double spriteSpanBlocks) {
        Double fallbackLengthIn() {
            return referenceLengthIn != null ? referenceLengthIn : previewLengthIn;
        }
    }

    private static final class RawCatalog {
        int schemaVersion;
        RawProfile[] profiles;
        RawRoute[] routes;
    }

    private static final class RawProfile {
        String id;
        String displayName;
        Double referenceLengthIn;
        Double previewLengthIn;
        Double maximumWeightLb;
        double spriteSpanBlocks;
    }

    private static final class RawRoute {
        String carrier;
        int model;
        String profile;
    }
}
