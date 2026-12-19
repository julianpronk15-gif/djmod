package com.djmod;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * DJ-mixer. Heeft stroom nodig (stroomkabel naar een stroomkast, evt. via rack) en speakers via XLR
 * (direct of via een rack). Telt beats voor de lichtmixers en levert inkomsten voor de kassa.
 */
public class DjMixerBlockEntity extends NodeBlockEntity {
    private boolean playing;
    private int trackIndex;
    private int trackTicks;
    private int beatTicks;
    private int rescan;
    private long beatEvents;
    private long halfEvents;
    private int lightLamps;
    private final List<BlockPos> speakers = new ArrayList<>();

    public DjMixerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DJ_MIXER, pos, state);
    }

    public DjTier tier() { return ((DjMixerBlock) getBlockState().getBlock()).tier(); }
    private ModSounds.Track track() { return ModSounds.TRACKS.get(trackIndex); }

    public boolean isPlaying() { return playing; }
    public int bpm() { return track().bpm(); }
    public long beatEvents() { return beatEvents; }
    public long halfEvents() { return halfEvents; }
    public int showScore() { return speakers.size() + lightLamps; }
    public int incomePerCycle() { return tier().income() + showScore() / 4; }

    // ---------- bediening ----------

    public void toggle(Player player) {
        if (!(level instanceof ServerLevel sl)) return;
        if (playing) {
            stop(sl);
            msg(player, "DJ-mixer " + tier().label() + ": gestopt");
            return;
        }
        if (!Cables.isPowered(sl, this)) {
            msg(player, "Geen stroom! Verbind de mixer met een stroomkast (stroomkabel, evt. via een rack).");
            return;
        }
        scan(sl);
        if (speakers.isEmpty()) {
            msg(player, "Geen speakers met stroom gevonden. Verbind speakers met XLR en stroomkabel.");
            return;
        }
        start(sl);
        msg(player, "DJ-mixer " + tier().label() + ": speelt " + track().name() + " - " + speakers.size()
                + " speakers, " + lightLamps + " lampen");
    }

    public void nextTrack(Player player) {
        if (!(level instanceof ServerLevel sl)) return;
        boolean was = playing;
        if (was) stop(sl);
        trackIndex = (trackIndex + 1) % ModSounds.TRACKS.size();
        if (was) start(sl);
        msg(player, "Nummer " + (trackIndex + 1) + ": " + track().name() + " (" + track().bpm() + " BPM)");
    }

    private static void msg(Player p, String s) { p.displayClientMessage(Component.literal(s), true); }

    private void start(ServerLevel sl) {
        playing = true;
        trackTicks = 0;
        beatTicks = 0;
        rescan = 100;
        playSound(sl);
    }

    private void stop(ServerLevel sl) {
        if (!playing) return;
        playing = false;
        for (ServerPlayer p : sl.players()) {
            p.connection.send(new ClientboundStopSoundPacket(track().sound().location(), SoundSource.RECORDS));
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) stop(sl);
        super.setRemoved();
    }

    // ---------- tick ----------

    public static void serverTick(Level level, BlockPos pos, BlockState state, DjMixerBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) return;
        be.tickCables(sl);
        if (be.playing) be.tick(sl);
    }

    private void tick(ServerLevel sl) {
        if (--rescan <= 0) {
            rescan = 100;
            if (!Cables.isPowered(sl, this)) { stop(sl); return; } // stroom kwijt
            scan(sl);
            if (speakers.isEmpty()) { stop(sl); return; }
        }
        if (trackTicks >= track().lengthSeconds() * 20) {
            playSound(sl);
            trackTicks = 0;
        }
        trackTicks++;

        int interval = Math.max(2, 1200 / track().bpm());
        if (beatTicks == 0) beatEvents++;
        else if (beatTicks == interval / 2) halfEvents++;
        if (++beatTicks >= interval) beatTicks = 0;
    }

    private void playSound(ServerLevel sl) {
        for (BlockPos sp : speakers) {
            sl.playSound(null, sp, track().sound(), SoundSource.RECORDS, tier().volume(), 1.0f);
        }
    }

    private void scan(ServerLevel sl) {
        speakers.clear();
        for (NodeBlockEntity n : Cables.reachable(sl, this, EnumSet.of(NodeKind.SPEAKER), CableType.XLR)) {
            if (speakers.size() >= tier().maxSpeakers()) break;
            if (Cables.isPowered(sl, n)) speakers.add(n.getBlockPos());
        }
        lightLamps = 0;
        for (NodeBlockEntity n : Cables.reachable(sl, this, EnumSet.of(NodeKind.LIGHT_MIXER), CableType.XLR)) {
            if (n instanceof LightMixerBlockEntity lm) lightLamps += lm.activeLampCount();
        }
    }
}
