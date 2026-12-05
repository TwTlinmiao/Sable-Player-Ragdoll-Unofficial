package dev.leo.sableplayerragdoll.neoforge.mixin;

import dev.leo.sableplayerragdoll.RagdollCollisionRules;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerRagdollCollisionPoseMixin {
    @Inject(method = "canPlayerFitWithinBlocksAndEntitiesWhen", at = @At("HEAD"))
    private void sablePlayerRagdoll$beginPoseCheck(Pose pose, CallbackInfoReturnable<Boolean> cir) {
        RagdollCollisionRules.beginPlayerPoseCheck();
    }

    @Inject(method = "canPlayerFitWithinBlocksAndEntitiesWhen", at = @At("RETURN"))
    private void sablePlayerRagdoll$endPoseCheck(Pose pose, CallbackInfoReturnable<Boolean> cir) {
        RagdollCollisionRules.endPlayerPoseCheck();
    }
}
