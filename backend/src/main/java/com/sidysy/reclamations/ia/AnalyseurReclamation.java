package com.sidysy.reclamations.ia;

import com.sidysy.reclamations.domaine.Analyse;

import java.time.LocalDate;

/** Analyse une réclamation : catégorie, gravité, sentiment, échéances réglementaires et brouillon de réponse. */
public sealed interface AnalyseurReclamation permits AnalyseurClaude, AnalyseurRegles {

    Analyse analyser(String auteur, String texte, LocalDate recueLe);

    /** Nom du moteur affiché dans l'interface. */
    String moteur();
}
