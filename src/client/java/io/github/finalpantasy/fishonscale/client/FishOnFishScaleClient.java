package io.github.finalpantasy.fishonscale.client;

import io.github.finalpantasy.fishonscale.client.update.GitHubUpdateChecker;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FishOnFishScaleClient implements ClientModInitializer {
    public static final String MOD_ID = "fishon-fish-scale";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("FishOn Fish Scale enabled: 342 calibrated fish profiles, caught length at 1 block = 1 meter, GUI normalized");
        GitHubUpdateChecker.register(
                MOD_ID,
                "FishOn Fish Scale",
                "finalpantasy",
                "fishon-fish-scale",
                LOGGER);
    }
}
