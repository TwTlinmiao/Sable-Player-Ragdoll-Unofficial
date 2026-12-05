package dev.leo.sableplayerragdoll.neoforge.client;

import dev.ryanhcode.sable.Sable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/** Resolves ragdoll lighting from the position where its sublevel is shown in the main world. */
public final class RagdollLighting {
    private RagdollLighting() {
    }

    public static int packedLight(BlockEntity blockEntity, int fallback) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || blockEntity.getLevel() == null) {
            return fallback;
        }

        Vec3 projectedPosition = Sable.HELPER.projectOutOfSubLevel(
                minecraft.level,
                Vec3.atCenterOf(blockEntity.getBlockPos())
        );
        if (projectedPosition == null) {
            return fallback;
        }

        return LevelRenderer.getLightColor(minecraft.level, BlockPos.containing(projectedPosition));
    }
}
