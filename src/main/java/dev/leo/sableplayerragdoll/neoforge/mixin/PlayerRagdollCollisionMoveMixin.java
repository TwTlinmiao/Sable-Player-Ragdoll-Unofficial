package dev.leo.sableplayerragdoll.neoforge.mixin;

import dev.leo.sableplayerragdoll.RagdollCollisionRules;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class PlayerRagdollCollisionMoveMixin {
    @Inject(method = "move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"))
    private void sablePlayerRagdoll$beginPlayerMovement(MoverType type, Vec3 movement, CallbackInfo ci) {
        if ((Object) this instanceof Player) {
            RagdollCollisionRules.beginPlayerMovement();
        }
    }

    @Inject(method = "move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V", at = @At("RETURN"))
    private void sablePlayerRagdoll$endPlayerMovement(MoverType type, Vec3 movement, CallbackInfo ci) {
        if ((Object) this instanceof Player) {
            RagdollCollisionRules.endPlayerMovement();
        }
    }
}
