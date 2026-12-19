package org.mc131.overload.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.mc131.overload.event.ServerOverloadGlitchManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;
import java.util.WeakHashMap;

@Mixin(HumanoidModel.class)
public abstract class OverloadedHumanoidModelMixin<T extends LivingEntity> {

    @Shadow public ModelPart head;
    @Shadow public ModelPart hat;
    @Shadow public ModelPart body;
    @Shadow public ModelPart rightArm;
    @Shadow public ModelPart leftArm;
    @Shadow public ModelPart rightLeg;
    @Shadow public ModelPart leftLeg;

    @Unique
    private final WeakHashMap<ModelPart, float[]> overload$appliedDeltas = new WeakHashMap<>();

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
    private void overload$revertBeforeAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        overload$revertAllParts();
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void overload$glitchLimbs(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof Player player)) return;
        var entry = ServerOverloadGlitchManager.getEntry(player.getUUID());
        if (entry == null || entry.remainingTicks() <= 0) return;

        long bucket = (long) (ageInTicks / 2.0F);
        Random rng = new Random(entry.seed() ^ (bucket * 0x9E3779B97F4A7C15L) ^ player.getUUID().getLeastSignificantBits());

        applyJitter(head, rng, 0.6F, 2.0F);
        applyJitter(hat, rng, 0.6F, 2.0F);
        applyJitter(body, rng, 0.4F, 1.5F);
        applyJitter(rightArm, rng, 1.4F, 4.0F);
        applyJitter(leftArm, rng, 1.4F, 4.0F);
        applyJitter(rightLeg, rng, 1.2F, 3.0F);
        applyJitter(leftLeg, rng, 1.2F, 3.0F);
    }

    @Unique
    private void applyJitter(ModelPart part, Random rng, float rotRange, float posRange) {
        if (part == null) return;
        float[] d = new float[]{
                (rng.nextFloat() * 2F - 1F) * rotRange,
                (rng.nextFloat() * 2F - 1F) * rotRange,
                (rng.nextFloat() * 2F - 1F) * rotRange,
                (rng.nextFloat() * 2F - 1F) * posRange,
                (rng.nextFloat() * 2F - 1F) * posRange,
                (rng.nextFloat() * 2F - 1F) * posRange
        };

        part.xRot += d[0];
        part.yRot += d[1];
        part.zRot += d[2];

        part.x += d[3];
        part.y += d[4];
        part.z += d[5];

        overload$appliedDeltas.put(part, d);
    }

    @Unique
    private void overload$revertAllParts() {
        if (overload$appliedDeltas.isEmpty()) return;
        for (var entry : overload$appliedDeltas.entrySet()) {
            ModelPart part = entry.getKey();
            float[] d = entry.getValue();
            if (part == null || d == null || d.length < 6) continue;
            part.xRot -= d[0];
            part.yRot -= d[1];
            part.zRot -= d[2];
            part.x -= d[3];
            part.y -= d[4];
            part.z -= d[5];
        }
        overload$appliedDeltas.clear();
    }
}