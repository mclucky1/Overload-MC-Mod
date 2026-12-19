package org.mc131.overload.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.mc131.overload.event.OverloadedClientUiGlitching;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(GuiGraphics.class)
public class OverloadedGuiGraphicsGlitchMixin {
    @ModifyVariable(
            method = "blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0,
            require = 0
    )
    private ResourceLocation overload$glitchBlit1(ResourceLocation location) {
        return overload$replace(location);
    }

    @ModifyVariable(
            method = "blit(Lnet/minecraft/resources/ResourceLocation;IIIFFIIII)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0,
            require = 0
    )
    private ResourceLocation overload$glitchBlit2(ResourceLocation location) {
        return overload$replace(location);
    }

    @ModifyVariable(
            method = "blit(Lnet/minecraft/resources/ResourceLocation;IIIIFFIIII)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0,
            require = 0
    )
    private ResourceLocation overload$glitchBlit3(ResourceLocation location) {
        return overload$replace(location);
    }

    @ModifyVariable(
            method = "blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0,
            require = 0
    )
    private ResourceLocation overload$glitchSprite1(ResourceLocation location) {
        return overload$replace(location);
    }

    @ModifyVariable(
            method = "blitSprite(Lnet/minecraft/resources/ResourceLocation;IIIII)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0,
            require = 0
    )
    private ResourceLocation overload$glitchSprite2(ResourceLocation location) {
        return overload$replace(location);
    }

    @ModifyVariable(
            method = "blitSprite(Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0,
            require = 0
    )
    private ResourceLocation overload$glitchSprite3(ResourceLocation location) {
        return overload$replace(location);
    }

    private static ResourceLocation overload$replace(ResourceLocation location) {
        if (!OverloadedClientUiGlitching.isGlitching()) return location;
        if (location.getNamespace().equals("overload")) return location;
        return MissingTextureAtlasSprite.getLocation();
    }
}
