package dev.leo.sableplayerragdoll.mob.client;

import java.lang.reflect.Method;

/** Temporarily clears ETF's active entity state so entity textures resolve to their base textures. */
final class ETFTextureBypass {
    private ETFTextureBypass() {
    }

    static Scope begin() {
        try {
            Class<?> stateClass;
            try {
                stateClass = Class.forName("traben.entity_texture_features.features.state.ETFState");
                Method mountNone = stateClass.getMethod("mountNone");
                Method unMount = stateClass.getMethod("unMount");
                mountNone.invoke(null);
                return () -> invoke(unMount, null);
            } catch (ClassNotFoundException ignored) {
                stateClass = Class.forName("traben.entity_texture_features.features.ETFRenderContext");
            }

            Method getCurrentEntity = stateClass.getMethod("getCurrentEntity");
            Object previous = getCurrentEntity.invoke(null);
            Method setCurrentEntity = null;
            for (Method method : stateClass.getMethods()) {
                if (method.getName().equals("setCurrentEntity") && method.getParameterCount() == 1) {
                    setCurrentEntity = method;
                    break;
                }
            }
            if (setCurrentEntity == null) return () -> {};
            setCurrentEntity.invoke(null, new Object[] {null});
            Method restoreMethod = setCurrentEntity;
            return () -> invoke(restoreMethod, previous);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return () -> {};
        }
    }

    private static void invoke(Method method, Object argument) {
        try {
            if (method.getParameterCount() == 0) method.invoke(null);
            else method.invoke(null, argument);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }

    @FunctionalInterface
    interface Scope extends AutoCloseable {
        @Override
        void close();
    }
}
