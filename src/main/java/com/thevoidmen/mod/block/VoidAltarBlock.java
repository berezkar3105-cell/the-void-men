package com.thevoidmen.mod.block;

import com.thevoidmen.mod.registry.ModItems;
import com.thevoidmen.mod.world.dimension.ModDimensions;
import com.thevoidmen.mod.world.dimension.VoidTransitionHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public class VoidAltarBlock extends Block {
    public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 4);

    public VoidAltarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(CHARGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGE);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        int charge = state.getValue(CHARGE);

        if (stack.is(ModItems.ABYSSAL_KEY.get())) {
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                triggerReturnOrWarn(level, pos, state, serverPlayer);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (stack.is(ModItems.VOID_SHARD.get()) && charge < 4) {
            if (!level.isClientSide()) {
                int nextCharge = charge + 1;
                level.setBlock(pos, state.setValue(CHARGE, nextCharge), 3);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS,
                        1.0F, 0.7F + nextCharge * 0.15F);
                player.displayClientMessage(
                        Component.translatable("message.thevoidmen.altar_charged", nextCharge, 4)
                                .withStyle(ChatFormatting.LIGHT_PURPLE),
                        true
                );
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (charge >= 4) {
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                if (triggerReturnOrWarn(level, pos, state, serverPlayer)) {
                    level.setBlock(pos, state.setValue(CHARGE, 0), 3);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (!level.isClientSide()) {
            player.displayClientMessage(
                    Component.translatable("message.thevoidmen.altar_needs_charge", charge, 4)
                            .withStyle(ChatFormatting.GRAY),
                    true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private boolean triggerReturnOrWarn(Level level, BlockPos pos, BlockState state, ServerPlayer player) {
        if (!level.dimension().equals(ModDimensions.THE_VOID_KEY)) {
            player.displayClientMessage(
                    Component.translatable("message.thevoidmen.altar_only_in_void").withStyle(ChatFormatting.RED),
                    true
            );
            return false;
        }
        level.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.2F, 0.9F);
        VoidTransitionHandler.returnToOverworld(player);
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int charge = state.getValue(CHARGE);
        if (charge > 0 && random.nextFloat() < 0.25F * charge) {
            level.addParticle(ParticleTypes.REVERSE_PORTAL,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.8,
                    pos.getY() + 1.05,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.8,
                    0.0, 0.06, 0.0);
        }
    }
}
