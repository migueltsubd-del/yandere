package com.example.animelegends.entity;

public enum CharacterRole {
    MELEE_BALANCED("Cuerpo a Cuerpo - Equilibrado"),
    MELEE_STRENGTH("Cuerpo a Cuerpo - Fuerza"),
    MELEE_SPEED("Cuerpo a Cuerpo - Velocidad"),
    RANGED_PROJECTILE("A Distancia - Proyectiles / Mágico"),
    SUPPORT_HEALER("Soporte - Curación y Mejoras");

    private final String displayName;

    CharacterRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
