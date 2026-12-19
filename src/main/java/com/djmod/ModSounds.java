package com.djmod;

import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
    /** Een nummer in de playlist. Pas bpm en lengthSeconds aan bij jouw .ogg-bestanden. */
    public record Track(String name, SoundEvent sound, int bpm, int lengthSeconds) {}

    private static SoundEvent register(String name) {
        Identifier id = DjMod.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static final SoundEvent TRACK_1 = register("track_1");
    public static final SoundEvent TRACK_2 = register("track_2");
    public static final SoundEvent TRACK_3 = register("track_3");

    public static final List<Track> TRACKS = List.of(
            new Track("Track 1", TRACK_1, 120, 180),
            new Track("Track 2", TRACK_2, 128, 180),
            new Track("Track 3", TRACK_3, 140, 180)
    );

    public static void init() {}
}
