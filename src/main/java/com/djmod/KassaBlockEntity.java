package com.djmod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class KassaBlockEntity extends BlockEntity {
    private static final int RADIUS = 12;
    private static final int MAX_COINS = 10000;

    private int coins;
    private int timer;

    public KassaBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.KASSA, pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, KassaBlockEntity be) {
        if (level instanceof ServerLevel sl && ++be.timer >= 200) { // elke 10 seconden
            be.timer = 0;
            be.earn(sl);
        }
    }

    private void earn(ServerLevel sl) {
        int gain = 0;
        BlockPos c = getBlockPos();
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-RADIUS, -RADIUS, -RADIUS), c.offset(RADIUS, RADIUS, RADIUS))) {
            if (!sl.hasChunkAt(p)) continue;
            if (sl.getBlockState(p).getBlock() instanceof DjMixerBlock
                    && sl.getBlockEntity(p) instanceof DjMixerBlockEntity m && m.isPlaying()) {
                gain += m.incomePerCycle();
            }
        }
        if (gain > 0) {
            coins = Math.min(MAX_COINS, coins + gain);
            setChanged();
        }
    }

    public void collect(Player player) {
        if (coins <= 0) {
            player.displayClientMessage(Component.literal(
                    "Kassa is leeg. Laat een DJ-mixer spelen binnen " + RADIUS + " blokken."), true);
            return;
        }
        int total = coins;
        coins = 0;
        setChanged();
        int left = total;
        while (left > 0) {
            int n = Math.min(64, left);
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.COIN, n));
            left -= n;
        }
        player.displayClientMessage(Component.literal("Kassa: +" + total + " munten"), true);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putInt("coins", coins);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        coins = in.getIntOr("coins", 0);
    }
}
