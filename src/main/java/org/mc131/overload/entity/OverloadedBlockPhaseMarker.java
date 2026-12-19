package org.mc131.overload.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class OverloadedBlockPhaseMarker extends Entity {
    public OverloadedBlockPhaseMarker(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    private int remainingTicks = 30;

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide) return;

        BlockPos pos = this.blockPosition();
        BlockState state = this.level().getBlockState(pos);

        if (state.isAir() || !this.level().isLoaded(pos)) {
            this.discard();
            return;
        }

        if (--this.remainingTicks <= 0) this.discard();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {

    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.remainingTicks = tag.getInt("RemainingTicks");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("remainingTicks", this.remainingTicks);
    }
}
