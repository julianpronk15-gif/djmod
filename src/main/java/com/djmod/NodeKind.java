package com.djmod;

public enum NodeKind {
    OUTLET("Stroomkast"), RACK("Rack"), SPEAKER("Speaker"), LAMP("Discolamp"),
    DJ_MIXER("DJ-mixer"), LIGHT_MIXER("Lichtmixer");

    private final String label;
    NodeKind(String label) { this.label = label; }
    public String label() { return label; }
}
