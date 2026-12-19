package com.djmod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Discolamp: 16 kleuren. Voor de lichtshow sluit je hem met XLR en stroom aan. */
public class LampBlock extends NodeBlock {
    public static final IntegerProperty COLOR = IntegerProperty.create("color", 0, 15);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public LampBlock(BlockBehaviour.Properties props) {
        super(props, NodeKind.LAMP);
        registerDefaultState(stateDefinition.any().setValue(COLOR, 0).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(COLOR, LIT);
    }

    /** Rechtsklik met lege hand: volgende kleur. Sneak+rechtsklik: aan/uit. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide()) {
            if (player.isShiftKeyDown()) {
                level.setBlock(pos, state.cycle(LIT), Block.UPDATE_ALL);
            } else {
                level.setBlock(pos, state.setValue(COLOR, (state.getValue(COLOR) + 1) % 16).setValue(LIT, true),
                        Block.UPDATE_ALL);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
