package com.sidysy.reclamations.ia;

import com.anthropic.client.AnthropicClient;
import com.anthropic.errors.AnthropicException;
import com.anthropic.helpers.BetaToolRunner;
import com.anthropic.models.beta.messages.BetaMessage;
import com.anthropic.models.beta.messages.MessageCreateParams;
import com.sidysy.reclamations.domaine.*;
import com.sidysy.reclamations.ia.outils.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;

/**
 * Agent IA : Claude lit la réclamation, appelle les outils métier (contrat, délais réglementaires, historique client),
 * puis enregistre son analyse avec l'outil « EnregistrerAnalyse ». La boucle d'appels d'outils est gérée par le
 * BetaToolRunner du SDK officiel. En cas d'échec (réseau, quota, refus), le moteur de règles prend le relais.
 */
public final class AnalyseurClaude implements AnalyseurReclamation {

    private static final Logger LOG = LoggerFactory.getLogger(AnalyseurClaude.class);

    static final String CONSIGNES = """
            Tu es l'assistant du service réclamations d'un assureur (auto, habitation, santé).
            Pour chaque réclamation reçue :
            1. Si un numéro de contrat figure dans le texte, appelle RechercherContrat.
            2. Appelle CalculerDelaisReglementaires avec la date de réception fournie.
            3. Appelle ConsulterHistoriqueClient avec le nom du client.
            4. Termine en appelant EnregistrerAnalyse une seule fois.
            Règles :
            - La gravité tient compte de l'urgence (client sans véhicule, logement inhabitable, santé), du ton, d'une menace
              de recours (médiateur, avocat), d'un contrat résilié ou introuvable et des réclamations précédentes.
            - Le brouillon de réponse est en français, courtois, personnalisé, rappelle l'échéance de réponse et ne promet
              aucune indemnisation : il sera relu et validé par un gestionnaire.
            - N'invente aucune information absente de la réclamation ou des outils.
            """;

    private final AnthropicClient client;
    private final String modele;
    private final AnalyseurRegles secours;

    public AnalyseurClaude(AnthropicClient client, String modele, AnalyseurRegles secours) {
        this.client = client;
        this.modele = modele;
        this.secours = secours;
    }

    @Override
    public String moteur() { return "claude"; }

    public String modele() { return modele; }

    @Override
    public Analyse analyser(String auteur, String texte, LocalDate recueLe) {
        ContexteOutils.Suivi suivi = ContexteOutils.demarrer();
        try {
            BetaToolRunner runner = client.beta().messages().toolRunner(MessageCreateParams.builder()
                    .model(modele)
                    .maxTokens(16000L)
                    .putAdditionalHeader("anthropic-beta", "structured-outputs-2025-11-13")
                    .system(CONSIGNES)
                    .addTool(RechercherContrat.class)
                    .addTool(CalculerDelaisReglementaires.class)
                    .addTool(ConsulterHistoriqueClient.class)
                    .addTool(EnregistrerAnalyse.class)
                    .addUserMessage("Réclamation reçue le " + recueLe + ", signée « " + (auteur == null ? "" : auteur) + " » :\n\n" + texte)
                    .build());
            BetaMessage dernier = null;
            for (BetaMessage message : runner) dernier = message;
            if (dernier != null && dernier.stopReason().map(r -> r.toString().equalsIgnoreCase("refusal")).orElse(false)) {
                LOG.warn("Analyse refusée par le modèle : moteur de règles utilisé");
                return secours.analyser(auteur, texte, recueLe);
            }
            EnregistrerAnalyse a = suivi.analyse;
            if (a == null) {
                LOG.warn("L'agent n'a pas enregistré d'analyse : moteur de règles utilisé");
                return secours.analyser(auteur, texte, recueLe);
            }
            return new Analyse(
                    Categorie.depuis(a.categorie), Gravite.depuis(a.gravite), Sentiment.depuis(a.sentiment),
                    a.resume, a.motsCles == null ? List.of() : a.motsCles, a.reponseProposee, a.actionSuivante,
                    a.numeroContrat == null || a.numeroContrat.isBlank() ? null : a.numeroContrat.trim().toUpperCase(),
                    DelaisReglementaires.accuseReception(recueLe), DelaisReglementaires.reponse(recueLe),
                    moteur(), List.copyOf(suivi.outils));
        } catch (AnthropicException e) {
            LOG.warn("Appel à Claude impossible ({}) : moteur de règles utilisé", e.getMessage());
            return secours.analyser(auteur, texte, recueLe);
        } finally {
            ContexteOutils.terminer();
        }
    }
}
