package com.example.simpleesp.module.movement;

import com.example.simpleesp.module.Module;
import net.minecraft.client.MinecraftClient;

/**
 * Look around freely: the camera turns with the mouse, but the player's own rotation (movement direction,
 * aim, what you hit) stays exactly as it was. Rendering is done by CameraMixin.
 */
public final class Freelook extends Module {
    public static Freelook I;

    public float yaw;
    public float pitch;

    public Freelook() {
        super("Freelook", "Rotate the camera without turning your player (use F5 for third person).", Category.MOVEMENT);
        I = this;
        persistEnabled = false;
    }

    @Override
    protected void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        yaw = mc.player.getYaw();
        pitch = mc.player.getPitch();
    }

    public void look(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Math.max(-90f, Math.min(90f, pitch + (float) dy * 0.15f));
    }

    @Override
    public void preTick(MinecraftClient mc) {
        if (mc.player == null) setEnabled(false);
    }
}
