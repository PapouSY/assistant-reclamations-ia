package com.sidysy.reclamations.domaine;

public enum Gravite {
    FAIBLE, MOYENNE, ELEVEE, CRITIQUE;

    public static Gravite depuis(String valeur) {
        try { return valueOf(valeur.trim().toUpperCase()); } catch (RuntimeException e) { return MOYENNE; }
    }
}
