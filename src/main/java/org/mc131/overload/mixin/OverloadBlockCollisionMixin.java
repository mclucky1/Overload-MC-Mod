package org.mc131.overload.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.mc131.overload.effect.ModEffectInit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public class OverloadBlockCollisionMixin {

    @Inject(
            method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void overload$applyPhasingEffect(BlockGetter level,
                                             BlockPos pos,
                                             CollisionContext context,
                                             CallbackInfoReturnable<VoxelShape> cir) {
        if (!(context instanceof EntityCollisionContext entityCollisionContext)) return;
        Entity entity = entityCollisionContext.getEntity();
        if (!(entity instanceof Player player)) return;

        if (!player.hasEffect(ModEffectInit.OVERLOADED)) return;

        BlockState state = (BlockState) (Object) this;
        if (state.getDestroySpeed(level, pos) < 0.0F) return;

        double dy = player.getDeltaMovement().y;
        if (dy > 0.05D) {
            cir.setReturnValue(Shapes.empty());
            return;
        }

        int centerX = Mth.floor(player.getX());
        int centerZ = Mth.floor(player.getZ());
        int feetBlockY = Mth.floor(player.getY() + 0.05D);

        if (pos.getY() >= feetBlockY) {
            cir.setReturnValue(Shapes.empty());
            return;
        }

        int topFloorY = Mth.floor(player.getY() - 0.05D);
        int bottomFloorY = dy < -0.1D
                ? Mth.floor(player.getY() + dy - 0.05D)
                : topFloorY;

        int minY = Math.min(topFloorY, bottomFloorY);
        int maxY = Math.max(topFloorY, bottomFloorY);

        boolean inThreeByThreeXZ = Math.abs(pos.getX() - centerX) <= 1
                && Math.abs(pos.getZ() - centerZ) <= 1;
        boolean isInFloorRange = pos.getY() >= minY && pos.getY() <= maxY;

        if (!player.isShiftKeyDown() && inThreeByThreeXZ && isInFloorRange) {
            return;
        }

        cir.setReturnValue(Shapes.empty());
    }
}