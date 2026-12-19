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

/** DJ-mixer. Rechtsklik = start/stop, sneak+rechtsklik = volgend nummer. */
public class DjMixerBlock extends NodeBlock {
    private final DjTier tier;

    public DjMixerBlock(BlockBehaviour.Properties props, DjTier tier) {
        super(props, NodeKind.DJ_MIXER);
        this.tier = tier;
    }

    public DjTier tier() { return tier; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DjMixerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                           BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return createTickerHelper(type, ModBlockEntities.DJ_MIXER, DjMixerBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof DjMixerBlockEntity mixer) {
            if (player.isShiftKeyDown()) mixer.nextTrack(player);
            else mixer.toggle(player);
        }
        return InteractionResult.SUCCESS;
    }
}
