package com.example.simpleesp;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SimpleESP implements ModInitializer {
   public static final String MOD_ID = "simpleesp";
   public static final Logger LOGGER = LoggerFactory.getLogger("simpleesp");

   public SimpleESP() {
   }

   public void onInitialize() {
      LOGGER.info("SimpleESP loaded (client-side only).");
   }
}
