package dev.leo.sableplayerragdoll.neoforge.mixin;

import com.mojang.brigadier.context.CommandContext;
import dev.leo.sableplayerragdoll.physics.RagdollAssemblyHelper;
import dev.leo.sableplayerragdoll.physics.RagdollExpireHelper;
import dev.leo.sableplayerragdoll.physics.RagdollSessionManager;
import dev.ryanhcode.sable.api.command.SubLevelArgumentType;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.ryanhcode.sable.command.SableSubLevelCommands", remap = false)
public abstract class SableRemoveRagdollCleanupMixin {
   @Inject(method = "executeRemoveSubLevelCommand", at = @At("HEAD"), remap = false)
   private static void sablePlayerRagdoll$releasePlayersBeforeSubLevelRemoval(
      CommandContext<CommandSourceStack> context,
      CallbackInfoReturnable<Integer> cir
   ) throws Exception {
      ServerLevel level = context.getSource().getLevel();
      SubLevelContainer container = SubLevelContainer.getContainer(level);
      if (container == null) return;

      Collection<ServerSubLevel> targets = SubLevelArgumentType.getSubLevels(context, "targets");
      Set<UUID> preparedRoots = new HashSet<>();
      for (ServerSubLevel target : targets) {
         UUID targetId = target.getUniqueId();
         UUID rootId = RagdollAssemblyHelper.linkedRoot(targetId);
         if (rootId == null) rootId = targetId;
         if (!preparedRoots.add(rootId)) continue;

         if (container.getSubLevel(rootId) instanceof ServerSubLevel serverRoot
            && RagdollSessionManager.isMarkedRagdoll(serverRoot)
            && RagdollSessionManager.getPlayerId(serverRoot) != null) {
            RagdollExpireHelper.prepareForExternalRemoval(level, serverRoot, "sable sub_level remove");
         }
      }
   }
}
