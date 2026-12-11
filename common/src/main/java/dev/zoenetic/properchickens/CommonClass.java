package dev.zoenetic.properchickens;

import dev.zoenetic.properchickens.platform.Services;

public class CommonClass {

    public static void init() {

        if (Services.PLATFORM.isModLoaded("properchickens")) {

            Constants.LOG.info("Proper Chickens is loaded!");
        }
    }
}