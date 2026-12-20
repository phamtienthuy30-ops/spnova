package com.example.simpleesp.module.render;

import com.example.simpleesp.module.Module;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.Vec3d;

/**
 * Detaches the camera from the player. The real player stays where it is (movement/attack keys are blocked),
 * the camera is moved by the keys and the mouse. Rendering is done by CameraMixin.
 */
public final class Freecam extends Module {
    public static Freecam I;

    public Vec3d pos = Vec3d.ZERO;
    private Vec3d prev = Vec3d.ZERO;
    public float yaw;
    public float pitch;

    private float speed = 0.8f;
    private boolean lockInput = true;
    public boolean showPlayer = true;

    public Freecam() {
        super("Freecam", "Fly the camera around without moving your player.", Category.RENDER);
        I = this;
        persistEnabled = false; // never come back ON after a restart
        num("Speed (blocks/tick)", 0.1, 5.0, false, () -> speed, v -> speed = (float) v);
        bool("Block player input", () -> lockInput, v -> lockInput = v);
        bool("Show player", () -> showPlayer, v -> showPlayer = v);
    }

    @Override
    protected void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        pos = prev = mc.player.getEyePos();
        yaw = mc.player.getYaw();
        pitch = mc.player.getPitch();
    }

    public Vec3d lerpedPos(float tickProgress) {
        return prev.lerp(pos, tickProgress);
    }

    public void look(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Math.max(-90f, Math.min(90f, pitch + (float) dy * 0.15f));
    }

    private static boolean down(MinecraftClient mc, KeyBinding k) {
        return InputUtil.isKeyPressed(mc.getWindow(), KeyBindingHelper.getBoundKeyOf(k).getCode());
    }

    @Override
    public void preTick(MinecraftClient mc) {
        if (mc.player == null) {
            setEnabled(false);
            return;
        }
        GameOptions o = mc.options;
        prev = pos;

        if (mc.currentScreen == null) {
            double f = (down(mc, o.forwardKey) ? 1 : 0) - (down(mc, o.backKey) ? 1 : 0);
            double s = (down(mc, o.leftKey) ? 1 : 0) - (down(mc, o.rightKey) ? 1 : 0);
            double v = (down(mc, o.jumpKey) ? 1 : 0) - (down(mc, o.sneakKey) ? 1 : 0);
            double yawRad = Math.toRadians(yaw);
            double dx = -Math.sin(yawRad) * f + Math.cos(yawRad) * s;
            double dz = Math.cos(yawRad) * f + Math.sin(yawRad) * s;
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len > 1) {
                dx /= len;
                dz /= len;
            }
            double sp = speed * (down(mc, o.sprintKey) ? 2.0 : 1.0);
            pos = pos.add(dx * sp, v * sp, dz * sp);
        }

        if (lockInput) {
            // runs before the game reads the keys this tick, so the real player stands still
            o.forwardKey.setPressed(false);
            o.backKey.setPressed(false);
            o.leftKey.setPressed(false);
            o.rightKey.setPressed(false);
            o.jumpKey.setPressed(false);
            o.sneakKey.setPressed(false);
            o.sprintKey.setPressed(false);
            o.attackKey.setPressed(false);
            o.useKey.setPressed(false);
            o.pickItemKey.setPressed(false);
            while (o.attackKey.wasPressed()) { }
            while (o.useKey.wasPressed()) { }
            while (o.pickItemKey.wasPressed()) { }
        }
    }
}
