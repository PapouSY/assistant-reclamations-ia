package com.sidysy.reclamations.ia;

import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.sidysy.reclamations.donnees.ContratRepository;
import com.sidysy.reclamations.donnees.ReclamationRepository;
import com.sidysy.reclamations.ia.outils.ContexteOutils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Choix du moteur : l'agent Claude si une clé d'API est fournie (variable ANTHROPIC_API_KEY),
 * sinon le moteur de règles. La clé n'est jamais écrite dans le code ni dans le dépôt.
 */
@Configuration
public class ConfigurationIA {

    private static final Logger LOG = LoggerFactory.getLogger(ConfigurationIA.class);

    @Bean
    AnalyseurReclamation analyseur(ContratRepository contrats, ReclamationRepository reclamations,
                                   @Value("${assistant.ia.modele:claude-opus-5-5}") String modele) {
        ContexteOutils.initialiser(contrats, reclamations);
        AnalyseurRegles regles = new AnalyseurRegles(contrats);
        String cle = System.getenv("ANTHROPIC_API_KEY");
        if (cle == null || cle.isBlank()) {
            LOG.info("Pas de clé ANTHROPIC_API_KEY : analyse par le moteur de règles (mode démonstration hors ligne)");
            return regles;
        }
        LOG.info("Analyse par l'agent Claude ({})", modele);
        return new AnalyseurClaude(AnthropicOkHttpClient.fromEnv(), modele, regles);
    }
}
