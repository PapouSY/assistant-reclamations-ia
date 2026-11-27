package com.sidysy.reclamations.domaine;

import java.time.LocalDate;
import java.util.List;

/**
 * Résultat de l'analyse d'une réclamation.
 *
 * @param moteur          « claude » (agent IA) ou « regles » (moteur de règles, sans clé d'API ou en secours)
 * @param outilsUtilises  outils métier appelés par l'agent, dans l'ordre
 */
public record Analyse(
        Categorie categorie,
        Gravite gravite,
        Sentiment sentiment,
        String resume,
        List<String> motsCles,
        String reponseProposee,
        String actionSuivante,
        String numeroContrat,
        LocalDate echeanceAccuseReception,
        LocalDate echeanceReponse,
        String moteur,
        List<String> outilsUtilises) {
}
