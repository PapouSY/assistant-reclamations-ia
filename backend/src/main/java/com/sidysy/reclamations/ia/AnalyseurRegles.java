package com.sidysy.reclamations.ia;

import com.sidysy.reclamations.domaine.*;
import com.sidysy.reclamations.donnees.ContratRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Moteur de règles (mots-clés) : utilisé sans clé d'API Claude, ou en secours si l'appel à l'IA échoue.
 * Il donne un résultat de même forme, pour comparer les deux approches.
 */
public final class AnalyseurRegles implements AnalyseurReclamation {

    static final Pattern NUMERO_CONTRAT = Pattern.compile("\\b(AUTO|HAB|SANTE)-\\d{4}-\\d{5}\\b", Pattern.CASE_INSENSITIVE);

    private static final Map<Categorie, List<String>> MOTS = new LinkedHashMap<>();
    static {
        MOTS.put(Categorie.SINISTRE_AUTO, List.of("voiture", "véhicule", "accident", "garage", "pare-brise", "carrosserie", "expert"));
        MOTS.put(Categorie.SINISTRE_HABITATION, List.of("dégât des eaux", "fuite", "cambriolage", "incendie", "logement", "maison", "appartement"));
        MOTS.put(Categorie.SANTE_REMBOURSEMENT, List.of("remboursement", "mutuelle", "soins", "dentaire", "optique", "hospitalisation", "tiers payant"));
        MOTS.put(Categorie.COTISATION_FACTURATION, List.of("cotisation", "prélèvement", "facture", "échéancier", "augmentation", "tarif"));
        MOTS.put(Categorie.RESILIATION, List.of("résiliation", "résilier", "mettre fin", "loi hamon", "chatel"));
        MOTS.put(Categorie.QUALITE_SERVICE, List.of("injoignable", "attente", "aucune réponse", "conseiller", "accueil", "relance"));
    }
    private static final List<String> COLERE = List.of("inadmissible", "scandale", "honteux", "inacceptable", "avocat", "médiateur", "plainte", "!!!");
    private static final List<String> URGENCE = List.of("urgent", "sans voiture", "sans logement", "inhabitable", "hospitalisé", "avocat", "médiateur");

    private final ContratRepository contrats;

    public AnalyseurRegles(ContratRepository contrats) { this.contrats = contrats; }

    @Override
    public String moteur() { return "regles"; }

    @Override
    public Analyse analyser(String auteur, String texte, LocalDate recueLe) {
        String t = texte.toLowerCase(Locale.FRENCH);
        List<String> outils = new ArrayList<>();

        Categorie categorie = Categorie.AUTRE;
        int meilleur = 0;
        List<String> motsCles = new ArrayList<>();
        for (var e : MOTS.entrySet()) {
            List<String> trouves = e.getValue().stream().filter(t::contains).toList();
            if (trouves.size() > meilleur) { meilleur = trouves.size(); categorie = e.getKey(); motsCles = new ArrayList<>(trouves); }
        }
        long colere = COLERE.stream().filter(t::contains).count();
        boolean urgent = URGENCE.stream().anyMatch(t::contains);
        Sentiment sentiment = colere >= 2 ? Sentiment.TRES_MECONTENT : colere == 1 || t.contains("déçu") || t.contains("mécontent") ? Sentiment.MECONTENT : Sentiment.NEUTRE;
        Gravite gravite = urgent && colere > 0 ? Gravite.CRITIQUE : urgent || colere >= 2 ? Gravite.ELEVEE : colere == 1 ? Gravite.MOYENNE : Gravite.FAIBLE;

        String numero = null;
        String infoContrat = "";
        var m = NUMERO_CONTRAT.matcher(texte);
        if (m.find()) {
            numero = m.group().toUpperCase();
            outils.add("rechercher_contrat");
            var c = contrats.trouver(numero);
            if (c.isPresent() && "RESILIE".equals(c.get().statut())) { infoContrat = " Le contrat " + numero + " est résilié : vérifier la date du sinistre."; gravite = Gravite.ELEVEE; }
            else if (c.isEmpty()) infoContrat = " Le numéro de contrat " + numero + " est introuvable : demander une précision au client.";
        }
        outils.add("calculer_delais_reglementaires");
        LocalDate ar = DelaisReglementaires.accuseReception(recueLe), rep = DelaisReglementaires.reponse(recueLe);

        String resume = "Réclamation " + libelle(categorie) + (numero != null ? " (contrat " + numero + ")" : "") + ", gravité " + switch (gravite) { case FAIBLE -> "faible"; case MOYENNE -> "moyenne"; case ELEVEE -> "élevée"; case CRITIQUE -> "critique"; } + "." + infoContrat;
        String reponse = "Bonjour " + (auteur == null || auteur.isBlank() ? "Madame, Monsieur" : auteur) + ",\n\n"
                + "Nous accusons réception de votre réclamation et vous remercions de nous avoir fait part de votre situation. "
                + "Votre demande est prise en charge par notre service " + libelle(categorie) + ". "
                + "Nous reviendrons vers vous au plus tard le " + ar.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                + " pour un premier point, et vous apporterons une réponse complète avant le " + rep.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ".\n\n"
                + "Nous restons à votre disposition.\n\nLe service réclamations";
        String action = switch (gravite) {
            case CRITIQUE -> "Escalader au responsable du service et rappeler le client sous 24 h.";
            case ELEVEE -> "Traiter en priorité et rappeler le client sous 48 h.";
            default -> "Envoyer l'accusé de réception et instruire le dossier.";
        };
        return new Analyse(categorie, gravite, sentiment, resume, motsCles, reponse, action, numero, ar, rep, moteur(), outils);
    }

    static String libelle(Categorie c) {
        return switch (c) {
            case SINISTRE_AUTO -> "sinistres automobile";
            case SINISTRE_HABITATION -> "sinistres habitation";
            case SANTE_REMBOURSEMENT -> "remboursements santé";
            case COTISATION_FACTURATION -> "cotisations";
            case RESILIATION -> "résiliations";
            case QUALITE_SERVICE -> "relation client";
            case AUTRE -> "réclamations";
        };
    }
}
