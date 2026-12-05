package dev.leo.sableplayerragdoll;

import dev.leo.sableplayerragdoll.config.RagdollSettings;
import java.util.function.BooleanSupplier;

public final class RagdollCollisionRules {
   private static BooleanSupplier localGrabActive = () -> false;
   private static final ThreadLocal<Integer> PLAYER_MOVEMENT_DEPTH = ThreadLocal.withInitial(() -> 0);
   private static final ThreadLocal<Integer> PLAYER_POSE_CHECK_DEPTH = ThreadLocal.withInitial(() -> 0);

   private RagdollCollisionRules() {
   }

   public static void setLocalGrabActive(BooleanSupplier supplier) {
      localGrabActive = supplier != null ? supplier : () -> false;
   }

   public static boolean suppressLocalCollision() {
      return localGrabActive.getAsBoolean();
   }

   public static void beginPlayerMovement() {
      PLAYER_MOVEMENT_DEPTH.set(PLAYER_MOVEMENT_DEPTH.get() + 1);
   }

   public static void endPlayerMovement() {
      decrement(PLAYER_MOVEMENT_DEPTH);
   }

   public static void beginPlayerPoseCheck() {
      PLAYER_POSE_CHECK_DEPTH.set(PLAYER_POSE_CHECK_DEPTH.get() + 1);
   }

   public static void endPlayerPoseCheck() {
      decrement(PLAYER_POSE_CHECK_DEPTH);
   }

   public static boolean suppressPlayerRagdollCollision() {
      return RagdollSettings.noPlayerRagdollCollision()
         && (PLAYER_MOVEMENT_DEPTH.get() > 0 || PLAYER_POSE_CHECK_DEPTH.get() > 0);
   }

   private static void decrement(ThreadLocal<Integer> depth) {
      int next = depth.get() - 1;
      if (next <= 0) {
         depth.remove();
      } else {
         depth.set(next);
      }
   }
}
