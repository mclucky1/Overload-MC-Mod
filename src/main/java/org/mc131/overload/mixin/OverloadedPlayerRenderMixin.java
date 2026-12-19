package org.mc131.overload.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.mc131.overload.event.ServerOverloadGlitchManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerRenderer.class)
public class OverloadedPlayerRenderMixin {
    @Inject(
            method = "getTextureLocation(Lnet/minecraft/client/player/AbstractClientPlayer;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void overload$glitchSkin(AbstractClientPlayer player, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!ServerOverloadGlitchManager.isGlitching(player.getUUID())) return;
        cir.setReturnValue(MissingTextureAtlasSprite.getLocation());
    }
}