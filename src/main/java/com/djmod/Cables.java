package com.djmod;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Zoekt door het kabelnetwerk. Racks geven signaal en stroom door; alle andere apparaten zijn eindpunten. */
public final class Cables {
    private Cables() {}

    public static NodeBlockEntity node(Level level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) return null;
        return level.getBlockEntity(pos) instanceof NodeBlockEntity n ? n : null;
    }

    public static List<NodeBlockEntity> reachable(Level level, NodeBlockEntity start, Set<NodeKind> wanted,
                                                  CableType type) {
        List<NodeBlockEntity> result = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        seen.add(start.getBlockPos());
        Deque<NodeBlockEntity> queue = new ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty()) {
            NodeBlockEntity cur = queue.poll();
            for (NodeBlockEntity.Link link : cur.links()) {
                if (link.type() != type) continue;
                if (!seen.add(link.target())) continue;
                NodeBlockEntity n = node(level, link.target());
                if (n == null) continue;
                NodeKind k = n.kind();
                if (wanted.contains(k)) result.add(n);
                else if (k == NodeKind.RACK) queue.add(n);
            }
        }
        return result;
    }

    public static boolean isPowered(Level level, NodeBlockEntity start) {
        if (start.kind() == NodeKind.OUTLET) return true;
        return !reachable(level, start, EnumSet.of(NodeKind.OUTLET), CableType.POWER).isEmpty();
    }
}
