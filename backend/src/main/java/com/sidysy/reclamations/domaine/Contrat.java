package com.sidysy.reclamations.domaine;

import java.time.LocalDate;

/** Contrat d'assurance (données fictives de démonstration). */
public record Contrat(String numero, String client, String produit, String statut, LocalDate dateEffet, int franchiseEuros) {
}
