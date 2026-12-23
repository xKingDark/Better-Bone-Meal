package com.xkingdark.betterbonemeal;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main implements ModInitializer {
    public static final String MOD_ID = "xkingdark";
    public static final Logger LOGGER = LoggerFactory.getLogger("Better Bone Meal");
    
    @Override
    public void onInitialize() {
        LOGGER.info("Version: {}", BuildInfo.VERSION);
        LOGGER.info("Branch: {}", BuildInfo.BRANCH);
        LOGGER.info("Commit hash: {}", BuildInfo.COMMIT_HASH);
        LOGGER.info("Build ID: {}", BuildInfo.BUILD_ID);
    }
}