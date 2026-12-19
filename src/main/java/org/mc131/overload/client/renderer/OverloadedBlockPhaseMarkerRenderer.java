package org.mc131.overload.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Matrix4f;
import org.mc131.overload.entity.OverloadedBlockPhaseMarker;

public class OverloadedBlockPhaseMarkerRenderer extends EntityRenderer<OverloadedBlockPhaseMarker> {
    private static final float HALF_SIZE = 0.502F;

    public OverloadedBlockPhaseMarkerRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(OverloadedBlockPhaseMarker entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(MissingTextureAtlasSprite.getLocation());

        poseStack.pushPose();
        poseStack.translate(0.0, 0.5, 0.0);

        VertexConsumer vc = bufferSource.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        Matrix4f pose = poseStack.last().pose();

        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();
        float s = HALF_SIZE;

        quad(vc, pose, -s, -s, -s,  s, -s, -s,  s,  s, -s, -s,  s, -s, u0, v1, u1, v0, packedLight);
        quad(vc, pose,  s, -s,  s, -s, -s,  s, -s,  s,  s,  s,  s,  s, u0, v1, u1, v0, packedLight);
        quad(vc, pose, -s, -s,  s, -s, -s, -s, -s,  s, -s, -s,  s,  s, u0, v1, u1, v0, packedLight);
        quad(vc, pose,  s, -s, -s,  s, -s,  s,  s,  s,  s,  s,  s, -s, u0, v1, u1, v0, packedLight);
        quad(vc, pose, -s,  s, -s, -s,  s,  s,  s,  s,  s,  s,  s, -s, u0, v1, u1, v0, packedLight);
        quad(vc, pose, -s, -s,  s, -s, -s, -s,  s, -s, -s,  s, -s,  s, u0, v1, u1, v0, packedLight);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    private static void quad(VertexConsumer vc, Matrix4f pose,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float u0, float v0, float u1, float v1,
                             int light) {
        vc.addVertex(pose, x0, y0, z0).setColor(255, 255, 255, 255).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
        vc.addVertex(pose, x1, y1, z1).setColor(255, 255, 255, 255).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
        vc.addVertex(pose, x2, y2, z2).setColor(255, 255, 255, 255).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
        vc.addVertex(pose, x3, y3, z3).setColor(255, 255, 255, 255).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
    }

    @Override
    public ResourceLocation getTextureLocation(OverloadedBlockPhaseMarker entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}