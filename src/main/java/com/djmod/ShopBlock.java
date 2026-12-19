package com.djmod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Winkel: sneak+rechtsklik = volgend product, rechtsklik = kopen met munten uit je inventory. */
public class ShopBlock extends Block {
    private record Entry(String label, Supplier<Item> item, int count, int price) {}

    private static final List<Entry> CATALOG = List.of(
            new Entry("Stroomkabel x8", () -> ModItems.POWER_CABLE, 8, 12),
            new Entry("XLR-kabel x8", () -> ModItems.XLR_CABLE, 8, 12),
            new Entry("Stroomkast", () -> ModBlocks.POWER_OUTLET.asItem(), 1, 10),
            new Entry("Rack", () -> ModBlocks.RACK.asItem(), 1, 20),
            new Entry("Speaker", () -> ModBlocks.SPEAKER.asItem(), 1, 8),
            new Entry("Discolamp", () -> ModBlocks.LAMP.asItem(), 1, 4),
            new Entry("DJ-mixer Basic", () -> ModBlocks.DJ_MIXER_BASIC.asItem(), 1, 30),
            new Entry("DJ-mixer Club", () -> ModBlocks.DJ_MIXER_CLUB.asItem(), 1, 120),
            new Entry("DJ-mixer Pro", () -> ModBlocks.DJ_MIXER_PRO.asItem(), 1, 400),
            new Entry("Lichtmixer Basic", () -> ModBlocks.LIGHT_MIXER_BASIC.asItem(), 1, 40),
            new Entry("Lichtmixer Pro", () -> ModBlocks.LIGHT_MIXER_PRO.asItem(), 1, 200),
            new Entry("Kassa", () -> ModBlocks.KASSA.asItem(), 1, 25)
    );

    private static final Map<UUID, Integer> SELECTED = new HashMap<>();

    public ShopBlock(BlockBehaviour.Properties props) { super(props); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        int idx = SELECTED.getOrDefault(player.getUUID(), 0) % CATALOG.size();

        if (player.isShiftKeyDown()) {
            idx = (idx + 1) % CATALOG.size();
            SELECTED.put(player.getUUID(), idx);
            Entry e = CATALOG.get(idx);
            msg(player, "Winkel [" + (idx + 1) + "/" + CATALOG.size() + "]: " + e.label() + " - " + e.price()
                    + " munten (rechtsklik = kopen)");
            return InteractionResult.SUCCESS;
        }

        Entry e = CATALOG.get(idx);
        int have = countCoins(player);
        if (have < e.price()) {
            msg(player, e.label() + " kost " + e.price() + " munten, je hebt er " + have
                    + ". (sneak+klik = ander product)");
            return InteractionResult.SUCCESS;
        }
        takeCoins(player, e.price());
        player.getInventory().placeItemBackInInventory(new ItemStack(e.item().get(), e.count()));
        msg(player, "Gekocht: " + e.label() + " (-" + e.price() + " munten, nog " + countCoins(player) + ")");
        return InteractionResult.SUCCESS;
    }

    private static int countCoins(Player player) {
        Inventory inv = player.getInventory();
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(ModItems.COIN)) total += s.getCount();
        }
        return total;
    }

    private static void takeCoins(Player player, int amount) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize() && amount > 0; i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(ModItems.COIN)) {
                int take = Math.min(amount, s.getCount());
                s.shrink(take);
                amount -= take;
            }
        }
    }

    private static void msg(Player p, String s) { p.displayClientMessage(Component.literal(s), true); }
}
