package com.example.simpleesp.module.combat;

import com.example.simpleesp.module.Module;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/**
 * When you right-click an End Crystal onto obsidian/bedrock, the crystal YOU placed is detonated automatically.
 * Only crystals on blocks you clicked are ever attacked (nothing else in the world is touched).
 */
public final class CrystalAura extends Module {
    private static final class Pending {
        final BlockPos base;
        int age;

        Pending(BlockPos base) {
            this.base = base;
        }
    }

    private final List<Pending> pending = new ArrayList<>();
    private int breakDelay = 0;
    private float range = 4.5f;
    private int minHealth = 4;
    private boolean swing = true;
    private int cooldown;

    public CrystalAura() {
        super("Crystal Aura", "Place a crystal on obsidian/bedrock and your own crystal is detonated automatically.", Category.COMBAT);
        num("Break delay (ticks)", 0, 10, true, () -> breakDelay, v -> breakDelay = (int) v);
        num("Range", 1, 6, false, () -> range, v -> range = (float) v);
        num("Min health", 0, 20, true, () -> minHealth, v -> minHealth = (int) v);
        bool("Swing hand", () -> swing, v -> swing = v);
    }

    /** Call once from the client initializer. */
    public void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!isEnabled() || !world.isClient()) return ActionResult.PASS;
            if (!player.getStackInHand(hand).isOf(Items.END_CRYSTAL)) return ActionResult.PASS;
            BlockState st = world.getBlockState(hit.getBlockPos());
            if (st.isOf(Blocks.OBSIDIAN) || st.isOf(Blocks.BEDROCK)) {
                pending.add(new Pending(hit.getBlockPos().toImmutable()));
            }
            return ActionResult.PASS; // never cancel the vanilla placement
        });
    }

    @Override
    protected void onDisable() {
        pending.clear();
    }

    @Override
    public void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        ClientWorld w = mc.world;
        if (p == null || w == null || mc.interactionManager == null) {
            pending.clear();
            return;
        }
        if (cooldown > 0) cooldown--;

        Iterator<Pending> it = pending.iterator();
        while (it.hasNext()) {
            Pending e = it.next();
            // the crystal entity appears a tick or two after the right-click; give up after 2 seconds
            if (++e.age > 40) {
                it.remove();
                continue;
            }
            List<EndCrystalEntity> found = w.getEntitiesByClass(EndCrystalEntity.class, new Box(e.base.up()), c -> true);
            if (found.isEmpty()) continue;

            EndCrystalEntity crystal = found.get(0);
            if (p.getHealth() + p.getAbsorptionAmount() <= minHealth) {
                it.remove(); // too low, do not blow ourselves up
                continue;
            }
            if (p.squaredDistanceTo(crystal) > (double) range * range) continue;
            if (cooldown > 0) continue;

            mc.interactionManager.attackEntity(p, crystal);
            if (swing) p.swingHand(Hand.MAIN_HAND);
            cooldown = breakDelay;
            it.remove();
        }
    }
}
