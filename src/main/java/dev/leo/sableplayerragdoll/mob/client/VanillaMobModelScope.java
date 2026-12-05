package dev.leo.sableplayerragdoll.mob.client;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;

/** Temporarily replaces the renderer and feature-layer models with independent vanilla models. */
final class VanillaMobModelScope implements AutoCloseable {
    private final List<Swap> swaps = new ArrayList<>();

    private VanillaMobModelScope(LivingEntity entity, LivingEntityRenderer<?, ?> renderer) {
        replaceModels(entity, renderer);
        for (RenderLayer<?, ?> layer : MobRagdollPartBlockEntityRenderer.layers(renderer)) {
            replaceModels(entity, layer);
        }
    }

    static VanillaMobModelScope open(LivingEntity entity, LivingEntityRenderer<?, ?> renderer) {
        return new VanillaMobModelScope(entity, renderer);
    }

    private void replaceModels(LivingEntity entity, Object owner) {
        for (Class<?> type = owner.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())
                        || !EntityModel.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object value = field.get(owner);
                    if (!(value instanceof EntityModel<?> original)) continue;
                    EntityModel<?> vanilla = VanillaMobModelFactory.create(entity, original);
                    if (vanilla != original && field.getType().isInstance(vanilla)) {
                        field.set(owner, vanilla);
                        swaps.add(new Swap(owner, field, original));
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                }
            }
        }
    }

    @Override
    public void close() {
        for (int index = swaps.size() - 1; index >= 0; index--) {
            Swap swap = swaps.get(index);
            try {
                swap.field().set(swap.owner(), swap.original());
            } catch (IllegalAccessException ignored) {
            }
        }
    }

    private record Swap(Object owner, Field field, EntityModel<?> original) {
    }
}
