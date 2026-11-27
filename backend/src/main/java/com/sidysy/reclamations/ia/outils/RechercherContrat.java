package com.sidysy.reclamations.ia.outils;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.function.Supplier;

@JsonClassDescription("Recherche un contrat d'assurance par son numéro (ex. AUTO-2024-00123) et renvoie le client, le produit, le statut (ACTIF ou RESILIE), la date d'effet et la franchise. À appeler dès qu'un numéro de contrat figure dans la réclamation.")
public class RechercherContrat implements Supplier<String> {

    @JsonPropertyDescription("Numéro du contrat tel qu'il figure dans la réclamation, ex. AUTO-2024-00123")
    public String numeroContrat;

    @Override
    public String get() {
        ContexteOutils.suivi().outils.add("rechercher_contrat");
        return ContexteOutils.contrats.trouver(numeroContrat)
                .map(c -> "{\"numero\":\"" + c.numero() + "\",\"client\":\"" + c.client() + "\",\"produit\":\"" + c.produit()
                        + "\",\"statut\":\"" + c.statut() + "\",\"dateEffet\":\"" + c.dateEffet() + "\",\"franchiseEuros\":" + c.franchiseEuros() + "}")
                .orElse("{\"erreur\":\"Aucun contrat ne porte le numéro " + numeroContrat + "\"}");
    }
}
