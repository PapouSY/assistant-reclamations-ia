package com.sidysy.reclamations.domaine;

public enum Sentiment {
    POSITIF, NEUTRE, MECONTENT, TRES_MECONTENT;

    public static Sentiment depuis(String valeur) {
        try { return valueOf(valeur.trim().toUpperCase()); } catch (RuntimeException e) { return NEUTRE; }
    }
}
