package com.example.animelegends.entity;

public enum FollowMode {
    FOLLOW(0, "Siguiendo"),
    STAY(1, "Esperando"),
    PATROL(2, "Patrullando");

    private final int id;
    private final String label;

    FollowMode(int id, String label) {
        this.id = id;
        this.label = label;
    }

    public int getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public static FollowMode byId(int id) {
        for (FollowMode mode : values()) {
            if (mode.id == id) {
                return mode;
            }
        }
        return FOLLOW;
    }

    public FollowMode next() {
        return byId((this.id + 1) % values().length);
    }
}
