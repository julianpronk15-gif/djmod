package com.djmod;

public enum CableType {
    POWER("Stroomkabel", 0xFF8800),
    XLR("XLR-kabel", 0x33DD55);

    public static final double MAX_LENGTH = 24.0;

    private final String label;
    private final int color;
    CableType(String label, int color) { this.label = label; this.color = color; }
    public String label() { return label; }
    public int color() { return color; }

    /** Mag deze kabel deze twee soorten apparaten verbinden? */
    public boolean canConnect(NodeKind a, NodeKind b) {
        if (this == POWER) {
            if (a == NodeKind.OUTLET && b == NodeKind.OUTLET) return false;
            boolean aSource = a == NodeKind.OUTLET || a == NodeKind.RACK;
            boolean bSource = b == NodeKind.OUTLET || b == NodeKind.RACK;
            return aSource || bSource;
        }
        // XLR (audio en lichtsignaal)
        return xlr(a, b) || xlr(b, a);
    }

    private static boolean xlr(NodeKind a, NodeKind b) {
        return switch (a) {
            case DJ_MIXER -> b == NodeKind.RACK || b == NodeKind.SPEAKER || b == NodeKind.LIGHT_MIXER;
            case LIGHT_MIXER -> b == NodeKind.RACK || b == NodeKind.LAMP;
            case RACK -> b != NodeKind.OUTLET;
            default -> false;
        };
    }
}
