package com.example.simpleesp.esp;

import com.example.simpleesp.config.ModConfig;
import java.util.Map;

public final class ShulkerEsp implements BlockEsp {
   private static final String SUFFIX = "_shulker_box";
   private static final Map<String, Integer> DYE_RGB = Map.ofEntries(
      Map.entry("white", 16383998),
      Map.entry("orange", 16351261),
      Map.entry("magenta", 13061821),
      Map.entry("light_blue", 3847130),
      Map.entry("yellow", 16701501),
      Map.entry("lime", 8439583),
      Map.entry("pink", 15961002),
      Map.entry("gray", 4673362),
      Map.entry("light_gray", 10329495),
      Map.entry("cyan", 1481884),
      Map.entry("purple", 8991416),
      Map.entry("blue", 3949738),
      Map.entry("brown", 8606770),
      Map.entry("green", 6192150),
      Map.entry("red", 11546150),
      Map.entry("black", 1908001)
   );

   public ShulkerEsp() {
   }

   @Override
   public boolean isEnabled() {
      return ModConfig.get().shulker.enabled;
   }

   @Override
   public Style match(String id) {
      if (!BlockIds.isShulker(id)) {
         return null;
      } else {
         ModConfig.ShulkerCfg c = ModConfig.get().shulker;
         int rgb = c.color;
         if (c.useDyeColors && id.endsWith("_shulker_box")) {
            Integer dye = DYE_RGB.get(id.substring(0, id.length() - "_shulker_box".length()));
            if (dye != null) {
               rgb = dye;
            }
         }

         return new Style(rgb, c.fillAlpha, c.outline);
      }
   }
}
