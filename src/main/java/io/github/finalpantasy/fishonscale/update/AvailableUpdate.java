package io.github.finalpantasy.fishonscale.update;

import java.net.URI;

public record AvailableUpdate(
        String installedVersion, String availableVersion, URI releaseUri) {}
