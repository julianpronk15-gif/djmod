package com.djmod;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Lichtmixer: volgt de beat van een DJ-mixer die via XLR (evt. via een rack) is verbonden en
 * bestuurt alle lampen die via XLR zijn aangesloten en stroom hebben.
 */
public class LightMixerBlockEntity extends NodeBlockEntity {
    private boolean enabled = true;
    private boolean powered;
    private boolean wasActive;
    private int rescan;
    private long beatIdx;
    private long seenBeat;
    private long seenHalf;
    private BlockPos syncPos;
    private final List<BlockPos> lamps = new ArrayList<>();
    private final List<BlockPos> mixers = new ArrayList<>();

    public LightMixerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LIGHT_MIXER, pos, state);
    }

    public LightTier tier() { return ((LightMixerBlock) getBlockState().getBlock()).tier(); }
    public int activeLampCount() { return lamps.size(); }

    // ---------- bediening ----------

    public void toggleEnabled(Player p) {
        enabled = !enabled;
        setChanged();
        if (!enabled && level instanceof ServerLevel sl) lampsOff(sl);
        msg(p, "Lichtmixer " + tier().label() + ": show " + (enabled ? "aan" : "uit"));
    }

    public void diagnose(Player p) {
        if (!(level instanceof ServerLevel sl)) return;
        scan(sl);
        msg(p, "Lichtmixer " + tier().label() + ": stroom " + (powered ? "ja" : "NEE") + ", DJ-mixers "
                + mixers.size() + ", lampen " + lamps.size() + "/" + tier().maxLamps()
                + ", " + tier().patterns() + " patronen");
    }

    private static void msg(Player p, String s) { p.displayClientMessage(Component.literal(s), true); }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putInt("enabled", enabled ? 1 : 0);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        enabled = in.getIntOr("enabled", 1) == 1;
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) lampsOff(sl);
        super.setRemoved();
    }

    // ---------- tick ----------

    public static void serverTick(Level level, BlockPos pos, BlockState state, LightMixerBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) return;
        be.tickCables(sl);
        be.tick(sl);
    }

    private void tick(ServerLevel sl) {
        if (--rescan <= 0) {
            rescan = 100;
            scan(sl);
        }
        DjMixerBlockEntity dj = enabled && powered ? findPlaying(sl) : null;
        if (dj == null) {
            if (wasActive) { lampsOff(sl); wasActive = false; syncPos = null; }
            return;
        }
        wasActive = true;
        if (!dj.getBlockPos().equals(syncPos)) {
            syncPos = dj.getBlockPos();
            seenBeat = dj.beatEvents();
            seenHalf = dj.halfEvents();
        }
        if (dj.beatEvents() != seenBeat) { seenBeat = dj.beatEvents(); beatIdx++; onBeat(sl); }
        if (dj.halfEvents() != seenHalf) { seenHalf = dj.halfEvents(); onOffBeat(sl); }
    }

    private DjMixerBlockEntity findPlaying(ServerLevel sl) {
        for (BlockPos p : mixers) {
            if (sl.hasChunkAt(p) && sl.getBlockEntity(p) instanceof DjMixerBlockEntity m && m.isPlaying()) return m;
        }
        return null;
    }

    private void scan(ServerLevel sl) {
        powered = Cables.isPowered(sl, this);
        lamps.clear();
        mixers.clear();
        for (NodeBlockEntity n : Cables.reachable(sl, this, EnumSet.of(NodeKind.DJ_MIXER), CableType.XLR)) {
            mixers.add(n.getBlockPos());
        }
        for (NodeBlockEntity n : Cables.reachable(sl, this, EnumSet.of(NodeKind.LAMP), CableType.XLR)) {
            if (lamps.size() >= tier().maxLamps()) break;
            if (Cables.isPowered(sl, n)) lamps.add(n.getBlockPos());
        }
        lamps.sort((a, b) -> a.getX() != b.getX() ? Integer.compare(a.getX(), b.getX())
                : a.getZ() != b.getZ() ? Integer.compare(a.getZ(), b.getZ()) : Integer.compare(a.getY(), b.getY()));
    }

    // ---------- patronen ----------

    private void onBeat(ServerLevel sl) {
        int pattern = (int) ((beatIdx / 8) % tier().patterns());
        int n = lamps.size();
        for (int i = 0; i < n; i++) {
            int color;
            boolean lit = true;
            switch (pattern) {
                case 0 -> color = (int) (beatIdx % 16);                 // alles gelijk, kleur wisselt
                case 1 -> color = (int) ((beatIdx + i) % 16);           // regenboog-chase
                case 2 -> color = (i % 2 == 0) ? 1 : 3;                 // oranje / lichtblauw
                case 3 -> { color = 4; lit = (i == beatIdx % n); }      // ping-pong: één lamp tegelijk
                case 4 -> color = sl.getRandom().nextInt(16);           // willekeurige kleuren
                default -> color = 0;                                   // witte strobe
            }
            setLamp(sl, lamps.get(i), color, lit);
        }
    }

    private void onOffBeat(ServerLevel sl) {
        int pattern = (int) ((beatIdx / 8) % tier().patterns());
        for (int i = 0; i < lamps.size(); i++) {
            boolean off = pattern == 5 || (pattern != 3 && (i + beatIdx) % 2 == 0);
            if (off) setLamp(sl, lamps.get(i), -1, false);
        }
    }

    private void lampsOff(ServerLevel sl) {
        for (BlockPos p : lamps) setLamp(sl, p, -1, false);
    }

    private static void setLamp(ServerLevel sl, BlockPos pos, int color, boolean lit) {
        if (!sl.hasChunkAt(pos)) return;
        BlockState s = sl.getBlockState(pos);
        if (!s.is(ModBlocks.LAMP)) return;
        BlockState ns = s.setValue(LampBlock.LIT, lit);
        if (color >= 0) ns = ns.setValue(LampBlock.COLOR, color);
        if (ns != s) sl.setBlock(pos, ns, Block.UPDATE_CLIENTS);
    }
}
