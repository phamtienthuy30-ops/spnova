package com.example.simpleesp.esp;

import com.example.simpleesp.config.ModConfig;

public final class StorageEsp implements BlockEsp {
   public StorageEsp() {
   }

   @Override
   public boolean isEnabled() {
      return ModConfig.get().storage.enabled;
   }

   @Override
   public Style match(String id) {
      if (!BlockIds.isStorage(id)) {
         return null;
      } else {
         ModConfig.EspCfg c = ModConfig.get().storage;
         return new Style(c.color, c.fillAlpha, c.outline);
      }
   }
}
