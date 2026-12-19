package com.djmod;

public enum LightTier {
    BASIC("Basic", 8, 3),
    PRO("Pro", 32, 6);

    private final String label;
    private final int maxLamps;
    private final int patterns;

    LightTier(String label, int maxLamps, int patterns) {
        this.label = label; this.maxLamps = maxLamps; this.patterns = patterns;
    }
    public String label() { return label; }
    public int maxLamps() { return maxLamps; }
    public int patterns() { return patterns; }
}
