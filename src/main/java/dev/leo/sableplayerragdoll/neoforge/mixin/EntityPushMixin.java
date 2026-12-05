package dev.leo.sableplayerragdoll.neoforge.mixin;

import dev.leo.sableplayerragdoll.config.RagdollSettings;
import dev.leo.sableplayerragdoll.entity.RagdollDollEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityPushMixin {
    @Inject(method = "isPushable", at = @At("HEAD"), cancellable = true)
    private void preventRagdollProxyPush(CallbackInfoReturnable<Boolean> cir) {
        if (RagdollSettings.noPlayerRagdollCollision() && (Object) this instanceof RagdollDollEntity) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void preventPlayerRagdollPush(Entity other, CallbackInfo ci) {
        if (!RagdollSettings.noPlayerRagdollCollision()) {
            return;
        }

        Entity self = (Entity) (Object) this;
        if (self instanceof RagdollDollEntity || other instanceof RagdollDollEntity) {
            ci.cancel();
        }
    }
}
