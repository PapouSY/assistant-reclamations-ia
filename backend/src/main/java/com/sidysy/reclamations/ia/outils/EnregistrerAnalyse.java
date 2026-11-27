package com.sidysy.reclamations.ia.outils;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.List;
import java.util.function.Supplier;

@JsonClassDescription("Enregistre l'analyse finale de la réclamation. À appeler une seule fois, en dernier, après avoir utilisé les autres outils.")
public class EnregistrerAnalyse implements Supplier<String> {

    @JsonPropertyDescription("Une valeur parmi : SINISTRE_AUTO, SINISTRE_HABITATION, SANTE_REMBOURSEMENT, COTISATION_FACTURATION, RESILIATION, QUALITE_SERVICE, AUTRE")
    public String categorie;

    @JsonPropertyDescription("Une valeur parmi : FAIBLE, MOYENNE, ELEVEE, CRITIQUE")
    public String gravite;

    @JsonPropertyDescription("Une valeur parmi : POSITIF, NEUTRE, MECONTENT, TRES_MECONTENT")
    public String sentiment;

    @JsonPropertyDescription("Résumé factuel de la réclamation en une ou deux phrases, pour le gestionnaire")
    public String resume;

    @JsonPropertyDescription("3 à 6 mots-clés")
    public List<String> motsCles;

    @JsonPropertyDescription("Brouillon de réponse au client, en français, courtois et personnalisé, qui rappelle l'échéance de réponse ; aucune promesse d'indemnisation")
    public String reponseProposee;

    @JsonPropertyDescription("Action recommandée au gestionnaire, en une phrase")
    public String actionSuivante;

    @JsonPropertyDescription("Numéro de contrat concerné, ou une chaîne vide s'il n'y en a pas")
    public String numeroContrat;

    @Override
    public String get() {
        ContexteOutils.suivi().outils.add("enregistrer_analyse");
        ContexteOutils.suivi().analyse = this;
        return "Analyse enregistrée.";
    }
}
