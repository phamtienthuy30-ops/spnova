package com.example.simpleesp.esp;

public final class BlockIds {
   private BlockIds() {
   }

   public static boolean isShulker(String id) {
      return id.endsWith("shulker_box");
   }

   public static boolean isChestLike(String id) {
      return id.equals("chest") || id.equals("trapped_chest") || id.equals("barrel") || id.equals("ender_chest");
   }

   public static boolean isStorage(String id) {
      return id.equals("chest") || id.equals("trapped_chest") || id.equals("barrel") || isShulker(id) || id.equals("hopper") || id.equals("dispenser");
   }

   public static boolean isSpawner(String id) {
      return id.equals("spawner");
   }

   public static boolean isTrialSpawner(String id) {
      return id.equals("trial_spawner");
   }
}
