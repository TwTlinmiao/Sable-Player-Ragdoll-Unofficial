package dev.leo.sableplayerragdoll.mob.client;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

/** Loads vanilla entity PNGs from the vanilla pack, bypassing higher-priority resource packs. */
public final class VanillaEntityTexture {
    private static final ConcurrentMap<ResourceLocation, ResourceLocation> TEXTURES = new ConcurrentHashMap<>();

    private VanillaEntityTexture() {
    }

    public static ResourceLocation resolve(ResourceLocation requested) {
        if (requested == null) return null;
        return TEXTURES.computeIfAbsent(requested, VanillaEntityTexture::loadVanillaTexture);
    }

    private static ResourceLocation loadVanillaTexture(ResourceLocation requested) {
        try {
            List<Resource> stack = Minecraft.getInstance().getResourceManager().getResourceStack(requested);
            for (Resource resource : stack) {
                if (!"vanilla".equals(resource.sourcePackId())) continue;
                try (InputStream input = resource.open()) {
                    NativeImage image = NativeImage.read(input);
                    return Minecraft.getInstance().getTextureManager().register(
                            "sable_vanilla_entity_" + Integer.toUnsignedString(requested.hashCode(), 36),
                            new DynamicTexture(image));
                }
            }
        } catch (IOException | RuntimeException ignored) {
        }
        // Modded entities have no vanilla-pack texture. Preserve their renderer's texture in that case.
        return requested;
    }
}
