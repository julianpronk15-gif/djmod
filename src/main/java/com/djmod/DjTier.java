package com.djmod;

/** Soorten DJ-mixers. income = munten per 10 seconden terwijl hij speelt (plus bonus voor de show). */
public enum DjTier {
    BASIC("Basic", 4, 2.0f, 1),
    CLUB("Club", 12, 3.0f, 3),
    PRO("Pro", 32, 4.0f, 8);

    private final String label;
    private final int maxSpeakers;
    private final float volume;
    private final int income;

    DjTier(String label, int maxSpeakers, float volume, int income) {
        this.label = label; this.maxSpeakers = maxSpeakers; this.volume = volume; this.income = income;
    }
    public String label() { return label; }
    public int maxSpeakers() { return maxSpeakers; }
    public float volume() { return volume; }
    public int income() { return income; }
}
