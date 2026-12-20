package com.example.simpleesp.mixin;

import com.example.simpleesp.module.movement.Freelook;
import com.example.simpleesp.module.render.Freecam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    /** Mouse movement for the local player goes to Freecam/Freelook instead of rotating the player. */
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void simpleesp$look(double dx, double dy, CallbackInfo ci) {
        if ((Object) this != MinecraftClient.getInstance().player) return;

        Freecam fc = Freecam.I;
        if (fc != null && fc.isEnabled()) {
            fc.look(dx, dy);
            ci.cancel();
            return;
        }
        Freelook fl = Freelook.I;
        if (fl != null && fl.isEnabled()) {
            fl.look(dx, dy);
            ci.cancel();
        }
    }
}
