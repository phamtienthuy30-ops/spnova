package com.example.simpleesp;

import com.example.simpleesp.config.ModConfig;
import com.example.simpleesp.esp.ChestEsp;
import com.example.simpleesp.esp.EspScanner;
import com.example.simpleesp.esp.ShulkerEsp;
import com.example.simpleesp.esp.StorageEsp;
import com.example.simpleesp.esp.SuspiciousChunkFinder;
import com.example.simpleesp.esp.Tracer;
import com.example.simpleesp.gui.MeteorGui;
import com.example.simpleesp.module.Modules;
import com.example.simpleesp.render.EspRenderHook;
import com.example.simpleesp.render.EspRenderer;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.util.Identifier;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.KeyBinding.Category;
import net.minecraft.client.util.InputUtil.Type;

public class SimpleESPClient implements ClientModInitializer {
   public SimpleESPClient() {
   }

   public void onInitializeClient() {
      ModConfig.load();
      Modules.init();
      Modules.load();
      Modules.CRYSTAL_AURA.register();
      Category category = Category.create(Identifier.of("simpleesp", "main"));
      KeyBinding openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.simpleesp.open_gui", Type.KEYSYM, 344, category));
      ShulkerEsp shulker = new ShulkerEsp();
      ChestEsp chest = new ChestEsp();
      StorageEsp storage = new StorageEsp();
      SuspiciousChunkFinder chunkFinder = new SuspiciousChunkFinder();
      Tracer tracer = new Tracer();
      EspScanner scanner = new EspScanner(List.of(shulker, chest, storage), chunkFinder);
      EspRenderer renderer = new EspRenderer();
      EspRenderHook hook = new EspRenderHook(scanner, renderer, tracer);
      ClientTickEvents.START_CLIENT_TICK.register(client -> Modules.preTick(client));
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         scanner.tick(client);
         Modules.tick(client);

         while (openGui.wasPressed()) {
            if (client.currentScreen == null) {
               client.setScreen(new MeteorGui());
            }
         }
      });
      WorldRenderEvents.BEFORE_TRANSLUCENT.register(hook::onWorldRender);
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)client -> {
         ModConfig.save();
         Modules.save();
         renderer.close();
      });
   }
}
