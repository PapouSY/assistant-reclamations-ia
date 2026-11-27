package com.sidysy.reclamations.ia.outils;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.sidysy.reclamations.ia.DelaisReglementaires;

import java.time.LocalDate;
import java.util.function.Supplier;

@JsonClassDescription("Calcule les échéances réglementaires de traitement d'une réclamation (recommandation ACPR 2022-R-01) : accusé de réception sous 10 jours ouvrables et réponse sous 2 mois. À appeler pour chaque réclamation.")
public class CalculerDelaisReglementaires implements Supplier<String> {

    @JsonPropertyDescription("Date de réception de la réclamation, au format AAAA-MM-JJ")
    public String dateReception;

    @Override
    public String get() {
        ContexteOutils.suivi().outils.add("calculer_delais_reglementaires");
        try {
            LocalDate d = LocalDate.parse(dateReception);
            return "{\"accuseReceptionAvant\":\"" + DelaisReglementaires.accuseReception(d) + "\",\"reponseAvant\":\"" + DelaisReglementaires.reponse(d) + "\"}";
        } catch (RuntimeException e) {
            return "{\"erreur\":\"Date invalide, format attendu AAAA-MM-JJ\"}";
        }
    }
}
