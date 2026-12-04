package com.example.obsesionmint.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;
import java.util.EnumSet;

/** Mint camina hasta un árbol cercano, corta troncos y los guarda en su barril. */
public class ChopTreeGoal extends Goal {
    private final MintEntity mint;
    private BlockPos target;
    private int chopped;
    private int cooldown;

    public ChopTreeGoal(MintEntity mint) {
        this.mint = mint;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (--cooldown > 0 || !mint.isChoppingTime()) return false;
        cooldown = 100;                                  // busca árboles cada 5 segundos
        target = findLog(mint.blockPosition(), 14, 8);
        return target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return target != null && chopped < 8 && mint.isChoppingTime();
    }

    @Override
    public void start() {
        chopped = 0;
        mint.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
    }

    @Override
    public void stop() {
        target = null;
        mint.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (target == null) return;
        ServerLevel level = (ServerLevel) mint.level();
        if (target.closerToCenterThan(mint.position(), 3.5)) {
            if (level.getBlockState(target).is(BlockTags.LOGS)) {
                ItemStack drop = new ItemStack(level.getBlockState(target).getBlock().asItem());
                mint.swing(InteractionHand.MAIN_HAND);
                level.destroyBlock(target, false);       // rompe el tronco (sin soltar item)
                mint.stash(drop);                        // lo guarda en el barril
                chopped++;
            }
            target = findLog(target, 3, 5);              // sigue con el siguiente tronco del mismo árbol
            if (target != null) {
                mint.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
            }
        } else if (mint.getNavigation().isDone()) {
            mint.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
        }
    }

    /** Busca el tronco más cercano a "center" (radio horizontal r, vertical v). */
    @Nullable
    private BlockPos findLog(BlockPos center, int r, int v) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-r, -3, -r), center.offset(r, v, r))) {
            if (mint.level().getBlockState(p).is(BlockTags.LOGS)) {
                double d = p.distSqr(center);
                if (d < bestDist) {
                    bestDist = d;
                    best = p.immutable();
                }
            }
        }
        return best;
    }
}
