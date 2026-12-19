package com.djmod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/** Lichtmixer. Rechtsklik = show aan/uit, sneak+rechtsklik = diagnose (wat is er aangesloten?). */
public class LightMixerBlock extends NodeBlock {
    private final LightTier tier;

    public LightMixerBlock(BlockBehaviour.Properties props, LightTier tier) {
        super(props, NodeKind.LIGHT_MIXER);
        this.tier = tier;
    }

    public LightTier tier() { return tier; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LightMixerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                           BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return createTickerHelper(type, ModBlockEntities.LIGHT_MIXER, LightMixerBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof LightMixerBlockEntity mixer) {
            if (player.isShiftKeyDown()) mixer.diagnose(player);
            else mixer.toggleEnabled(player);
        }
        return InteractionResult.SUCCESS;
    }
}
