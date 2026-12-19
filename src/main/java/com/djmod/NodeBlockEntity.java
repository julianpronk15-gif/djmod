package com.djmod;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** Elk apparaat dat je met kabels kunt verbinden. Bewaart de kabels en tekent ze met deeltjes. */
public class NodeBlockEntity extends BlockEntity {
    public record Link(BlockPos target, CableType type) {}

    private final List<Link> links = new ArrayList<>();
    private int particleTimer;

    public NodeBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.NODE, pos, state);
    }

    protected NodeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public NodeKind kind() {
        return getBlockState().getBlock() instanceof NodeBlock nb ? nb.kind() : NodeKind.RACK;
    }

    public List<Link> links() { return links; }

    public boolean hasLink(BlockPos target, CableType type) {
        for (Link l : links) if (l.target().equals(target) && l.type() == type) return true;
        return false;
    }

    public void addLink(BlockPos target, CableType type) {
        if (!hasLink(target, type)) {
            links.add(new Link(target.immutable(), type));
            setChanged();
        }
    }

    public void removeLinkTo(BlockPos target, CableType type) {
        if (links.removeIf(l -> l.target().equals(target) && l.type() == type)) setChanged();
    }

    /** Haalt alle kabels van dit type weg en geeft de posities van de andere uiteinden terug. */
    public List<BlockPos> removeLinks(CableType type) {
        List<BlockPos> removed = new ArrayList<>();
        links.removeIf(l -> {
            if (l.type() == type) { removed.add(l.target()); return true; }
            return false;
        });
        if (!removed.isEmpty()) setChanged();
        return removed;
    }

    // ---------- opslaan ----------

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putInt("linkCount", links.size());
        for (int i = 0; i < links.size(); i++) {
            Link l = links.get(i);
            out.putInt("x" + i, l.target().getX());
            out.putInt("y" + i, l.target().getY());
            out.putInt("z" + i, l.target().getZ());
            out.putInt("t" + i, l.type().ordinal());
        }
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        links.clear();
        int n = in.getIntOr("linkCount", 0);
        for (int i = 0; i < n; i++) {
            int t = in.getIntOr("t" + i, 0);
            if (t < 0 || t >= CableType.values().length) continue;
            links.add(new Link(new BlockPos(in.getIntOr("x" + i, 0), in.getIntOr("y" + i, 0),
                    in.getIntOr("z" + i, 0)), CableType.values()[t]));
        }
    }

    // ---------- kabels tekenen (deeltjes) ----------

    public static void serverTick(Level level, BlockPos pos, BlockState state, NodeBlockEntity be) {
        if (level instanceof ServerLevel sl) be.tickCables(sl);
    }

    protected void tickCables(ServerLevel sl) {
        if (++particleTimer < 20 || links.isEmpty()) return;
        particleTimer = 0;
        BlockPos pos = getBlockPos();
        Vec3 a = Vec3.atCenterOf(pos);
        if (sl.getNearestPlayer(a.x, a.y, a.z, 32, false) == null) return;
        for (Link l : links) {
            if (l.target().asLong() < pos.asLong()) continue; // elke kabel maar één keer tekenen
            Vec3 b = Vec3.atCenterOf(l.target());
            int steps = Math.max(1, (int) a.distanceTo(b));
            DustParticleOptions dust = new DustParticleOptions(l.type().color(), 0.8f);
            for (int i = 0; i <= steps; i++) {
                Vec3 p = a.lerp(b, (double) i / steps);
                sl.sendParticles(dust, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
        }
    }
}
