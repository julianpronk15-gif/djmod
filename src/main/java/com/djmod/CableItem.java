package com.djmod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Kabel: rechtsklik op apparaat 1 en daarna op apparaat 2 om te verbinden (kost 1 kabel).
 * Sneak+rechtsklik met de kabel op een apparaat haalt alle kabels van dat type weg (je krijgt ze terug).
 */
public class CableItem extends Item {
    private record Pending(ResourceKey<Level> dim, BlockPos pos) {}
    private static final Map<UUID, Pending> PENDING = new HashMap<>();

    private final CableType type;

    public CableItem(Item.Properties props, CableType type) {
        super(props);
        this.type = type;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player player = ctx.getPlayer();
        BlockPos pos = ctx.getClickedPos();
        Level level = ctx.getLevel();
        if (player == null || !(level.getBlockState(pos).getBlock() instanceof NodeBlock)) {
            return InteractionResult.PASS;
        }
        return handle(level, pos, player, ctx.getItemInHand(), player.isShiftKeyDown());
    }

    public InteractionResult handle(Level level, BlockPos pos, Player player, ItemStack stack, boolean cut) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof NodeBlockEntity node)) return InteractionResult.PASS;

        if (cut) {
            List<BlockPos> removed = node.removeLinks(type);
            for (BlockPos t : removed) {
                if (level.getBlockEntity(t) instanceof NodeBlockEntity other) other.removeLinkTo(pos, type);
            }
            if (!removed.isEmpty() && !player.isCreative()) {
                player.getInventory().placeItemBackInInventory(new ItemStack(this, removed.size()));
            }
            msg(player, removed.isEmpty() ? "Geen " + type.label() + "s op dit apparaat"
                    : removed.size() + " " + type.label() + "(s) losgekoppeld");
            return InteractionResult.SUCCESS;
        }

        Pending first = PENDING.get(player.getUUID());
        if (first == null || first.dim() != level.dimension()) {
            PENDING.put(player.getUUID(), new Pending(level.dimension(), pos.immutable()));
            msg(player, type.label() + ": " + node.kind().label() + " gekozen. Klik nu op het tweede apparaat.");
            return InteractionResult.SUCCESS;
        }

        PENDING.remove(player.getUUID());
        if (first.pos().equals(pos)) {
            msg(player, "Kabel geannuleerd.");
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(first.pos()) instanceof NodeBlockEntity other)) {
            msg(player, "Het eerste apparaat bestaat niet meer.");
            return InteractionResult.SUCCESS;
        }
        if (Math.sqrt(first.pos().distSqr(pos)) > CableType.MAX_LENGTH) {
            msg(player, "Te ver weg! Een kabel is maximaal " + (int) CableType.MAX_LENGTH + " blokken lang.");
            return InteractionResult.SUCCESS;
        }
        if (!type.canConnect(other.kind(), node.kind())) {
            msg(player, type.label() + " past niet tussen " + other.kind().label() + " en " + node.kind().label() + ".");
            return InteractionResult.SUCCESS;
        }
        if (other.hasLink(pos, type)) {
            msg(player, "Deze apparaten zijn al verbonden.");
            return InteractionResult.SUCCESS;
        }
        other.addLink(pos, type);
        node.addLink(first.pos(), type);
        if (!player.isCreative()) stack.shrink(1);
        msg(player, type.label() + ": " + other.kind().label() + " verbonden met " + node.kind().label() + ".");
        return InteractionResult.SUCCESS;
    }

    private static void msg(Player player, String text) {
        player.displayClientMessage(Component.literal(text), true);
    }
}
