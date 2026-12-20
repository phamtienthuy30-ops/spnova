package com.example.simpleesp.mixin;

import com.example.simpleesp.module.movement.Freelook;
import com.example.simpleesp.module.render.Freecam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    private boolean thirdPerson;

    @Shadow
    protected abstract void setPos(double x, double y, double z);

    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Unique
    private Entity simpleesp$swapped;
    @Unique
    private float simpleesp$yaw, simpleesp$pitch, simpleesp$lastYaw, simpleesp$lastPitch;

    /**
     * Freelook: temporarily give the camera's focused entity the freelook rotation while the camera is
     * computed (so first/third person offsets and wall clipping all keep working), then restore it.
     */
    @Inject(method = "update", at = @At("HEAD"))
    private void simpleesp$head(World area, Entity focused, boolean third, boolean inverse, float tickProgress, CallbackInfo ci) {
        Freelook fl = Freelook.I;
        if (fl == null || !fl.isEnabled()) return;
        if (Freecam.I != null && Freecam.I.isEnabled()) return;
        if (focused != MinecraftClient.getInstance().player) return;

        simpleesp$swapped = focused;
        simpleesp$yaw = focused.getYaw();
        simpleesp$pitch = focused.getPitch();
        simpleesp$lastYaw = focused.lastYaw;
        simpleesp$lastPitch = focused.lastPitch;
        focused.setYaw(fl.yaw);
        focused.setPitch(fl.pitch);
        focused.lastYaw = fl.yaw;
        focused.lastPitch = fl.pitch;
    }

    @Inject(method = "update", at = @At("RETURN"))
    private void simpleesp$tail(World area, Entity focused, boolean third, boolean inverse, float tickProgress, CallbackInfo ci) {
        if (simpleesp$swapped != null) {
            simpleesp$swapped.setYaw(simpleesp$yaw);
            simpleesp$swapped.setPitch(simpleesp$pitch);
            simpleesp$swapped.lastYaw = simpleesp$lastYaw;
            simpleesp$swapped.lastPitch = simpleesp$lastPitch;
            simpleesp$swapped = null;
        }

        Freecam fc = Freecam.I;
        if (fc != null && fc.isEnabled()) {
            Vec3d p = fc.lerpedPos(tickProgress);
            setRotation(fc.yaw, fc.pitch);
            setPos(p.x, p.y, p.z);
            thirdPerson = fc.showPlayer; // lets the game draw your own player model
        }
    }
}
