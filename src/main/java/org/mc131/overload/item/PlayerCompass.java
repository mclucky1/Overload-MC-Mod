package org.mc131.overload.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PlayerCompass extends CompassItem {
    private static final String TAG_TARGET_UUID = "PlayerUUID";
    private static final String TAG_TARGET_NAME = "PlayerName";

    private static final double TRIGGER_RANGE = 20;
    private static final String TAG_IN_RANGE = "TargetInRange";

    public PlayerCompass(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack _stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof ServerPlayer targetPlayer)) {
            return InteractionResult.PASS;
        }

        if (!player.level().isClientSide) {
            ItemStack stack = player.getItemInHand(hand);
            bind(stack, targetPlayer);
            player.displayClientMessage(Component.translatable("message.overload.player_compass.bound_player", targetPlayer.getGameProfile().getName()).withStyle(ChatFormatting.GREEN), true);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                unbind(stack);
                player.displayClientMessage(
                        Component.translatable("message.overload.player_compass.unbound_player").withStyle(ChatFormatting.GREEN),
                        true
                );
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (level.isClientSide || level.getServer() == null) return;

        UUID targetId = getBoundUUID(stack);
        if (targetId == null) return;

        boolean inRange;
        ServerPlayer targetPlayer = level.getServer().getPlayerList().getPlayer(targetId);
        if (targetPlayer != null && targetPlayer.level().dimension().equals(level.dimension())) {
            BlockPos targetPos = targetPlayer.blockPosition();
            inRange = entity.position().distanceToSqr(targetPlayer.position()) <= TRIGGER_RANGE * TRIGGER_RANGE;
            stack.set(DataComponents.LODESTONE_TRACKER,
                    new LodestoneTracker(Optional.of(GlobalPos.of(level.dimension(), targetPos)), false));
        }
        else {
            stack.remove(DataComponents.LODESTONE_TRACKER);
            inRange = false;
        }

        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(TAG_IN_RANGE, inRange));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        UUID targetID = getBoundUUID(stack);
        if (targetID != null) {
            String targetName = getBoundName(stack);
            tooltipComponents.add(Component.translatable("tooltip.overload.player_compass.bound_to", targetName));
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getBoolean(TAG_IN_RANGE);
    }

    private static void bind(ItemStack stack, ServerPlayer target) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.putUUID(TAG_TARGET_UUID, target.getUUID());
            tag.putString(TAG_TARGET_NAME, target.getGameProfile().getName());
        });
    }

    private static void unbind(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.remove(TAG_TARGET_UUID);
            tag.remove(TAG_TARGET_NAME);
        });
        stack.remove(DataComponents.LODESTONE_TRACKER);
    }

    private static UUID getBoundUUID(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return null;
        CompoundTag tag = data.copyTag();
        return tag.hasUUID(TAG_TARGET_UUID) ? tag.getUUID(TAG_TARGET_UUID) : null;
    }

    private static String getBoundName(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return Component.translatable("message.overload.player_compass.compass_unknown").getString();
        String name = data.copyTag().getString(TAG_TARGET_NAME);
        return name.isEmpty() ? Component.translatable("message.overload.player_compass.compass_unknown").getString() : name;
    }

    private static String getCompassDirection(double dx, double dz) {
        double angle = Math.toDegrees(Math.atan2(-dx, dz));
        if (angle < 0) angle += 360;
        String[] dirs = {"S", "SW", "W", "NW", "N", "NO", "O", "SO"};
        int index = (int) Math.round(angle / 45) % 8;
        return dirs[index];
    }
}
