package com.sidysy.reclamations.domaine;

public enum Categorie {
    SINISTRE_AUTO, SINISTRE_HABITATION, SANTE_REMBOURSEMENT, COTISATION_FACTURATION, RESILIATION, QUALITE_SERVICE, AUTRE;

    /** Conversion tolérante d'une valeur venue de l'IA ou d'un formulaire. */
    public static Categorie depuis(String valeur) {
        try { return valueOf(valeur.trim().toUpperCase()); } catch (RuntimeException e) { return AUTRE; }
    }
}
