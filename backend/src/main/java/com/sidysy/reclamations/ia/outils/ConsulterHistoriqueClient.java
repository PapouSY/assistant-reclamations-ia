package com.sidysy.reclamations.ia.outils;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.function.Supplier;

@JsonClassDescription("Indique combien de réclamations ce client a déjà déposées. Une réclamation répétée augmente la gravité.")
public class ConsulterHistoriqueClient implements Supplier<String> {

    @JsonPropertyDescription("Nom du client tel qu'il signe la réclamation")
    public String nomClient;

    @Override
    public String get() {
        ContexteOutils.suivi().outils.add("consulter_historique_client");
        long n = nomClient == null || nomClient.isBlank() ? 0 : ContexteOutils.reclamations.countByAuteurIgnoreCase(nomClient.trim());
        return "{\"reclamationsPrecedentes\":" + n + "}";
    }
}
