package dev.leo.sableplayerragdoll.mob.client;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.entity.LivingEntity;

/** Recreates a vanilla entity model from the unbaked layer definitions owned by Minecraft. */
final class VanillaMobModelFactory {
    private static final Field MODEL_ROOTS = findRootsField();

    private VanillaMobModelFactory() {
    }

    @SuppressWarnings("unchecked")
    static EntityModel<?> create(LivingEntity entity, EntityModel<?> currentModel) {
        if (MODEL_ROOTS == null || currentModel == null) {
            return currentModel;
        }
        try {
            EntityModelSet modelSet = Minecraft.getInstance().getEntityModels();
            Object value = MODEL_ROOTS.get(modelSet);
            if (!(value instanceof Map<?, ?> roots)) {
                return currentModel;
            }
            LayerDefinition definition = findDefinition(roots, entity, currentModel.getClass());
            if (definition == null) {
                return currentModel;
            }
            ModelPart root = definition.bakeRoot();
            EntityModel<?> vanilla = construct(currentModel.getClass(), root);
            return vanilla == null ? currentModel : vanilla;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return currentModel;
        }
    }

    private static LayerDefinition findDefinition(Map<?, ?> roots, LivingEntity entity, Class<?> modelClass) {
        String entityName = entity.getType().builtInRegistryHolder().key().location().getPath()
                .replaceAll("[^a-zA-Z0-9]", "").toUpperCase(Locale.ROOT);
        String modelName = modelClass.getSimpleName().replaceAll("Model$", "")
                .replaceAll("[^a-zA-Z0-9]", "").toUpperCase(Locale.ROOT);
        for (String candidate : new String[] {entityName, modelName}) {
            for (Field field : ModelLayers.class.getFields()) {
                if (!Modifier.isStatic(field.getModifiers()) || field.getType() != ModelLayerLocation.class
                        || !field.getName().equalsIgnoreCase(candidate)) {
                    continue;
                }
                try {
                    Object layer = field.get(null);
                    Object definition = roots.get(layer);
                    if (definition instanceof LayerDefinition layerDefinition) {
                        return layerDefinition;
                    }
                } catch (IllegalAccessException ignored) {
                }
            }
        }
        return null;
    }

    private static EntityModel<?> construct(Class<?> modelClass, ModelPart root) {
        for (Constructor<?> constructor : modelClass.getDeclaredConstructors()) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 0 || !parameters[0].isAssignableFrom(ModelPart.class)) {
                continue;
            }
            Object[] arguments = new Object[parameters.length];
            arguments[0] = root;
            boolean supported = true;
            for (int index = 1; index < parameters.length; index++) {
                Class<?> parameter = parameters[index];
                if (parameter == boolean.class) arguments[index] = false;
                else if (parameter == int.class) arguments[index] = 0;
                else if (parameter == float.class) arguments[index] = 0.0F;
                else if (parameter == double.class) arguments[index] = 0.0D;
                else if (parameter == long.class) arguments[index] = 0L;
                else if (parameter == short.class) arguments[index] = (short) 0;
                else if (parameter == byte.class) arguments[index] = (byte) 0;
                else if (parameter == char.class) arguments[index] = '\0';
                else {
                    supported = false;
                    break;
                }
            }
            if (!supported) continue;
            try {
                constructor.setAccessible(true);
                Object model = constructor.newInstance(arguments);
                if (model instanceof EntityModel<?> entityModel) {
                    return entityModel;
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
        return null;
    }

    private static Field findRootsField() {
        for (Class<?> type = EntityModelSet.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        return field;
                    } catch (RuntimeException ignored) {
                    }
                }
            }
        }
        return null;
    }
}
