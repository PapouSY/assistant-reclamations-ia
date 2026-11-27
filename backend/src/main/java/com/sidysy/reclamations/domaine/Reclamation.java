package com.sidysy.reclamations.domaine;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Réclamation reçue et son analyse (la réponse proposée reste un brouillon à valider par un gestionnaire). */
@Entity
public class Reclamation {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime recueLe;
    private String auteur;
    @Column(length = 5000)
    private String texte;
    @Enumerated(EnumType.STRING)
    private Categorie categorie;
    @Enumerated(EnumType.STRING)
    private Gravite gravite;
    @Enumerated(EnumType.STRING)
    private Sentiment sentiment;
    @Column(length = 1000)
    private String resume;
    @Column(length = 5000)
    private String reponseProposee;
    @Column(length = 1000)
    private String actionSuivante;
    private String numeroContrat;
    private java.time.LocalDate echeanceAccuseReception;
    private java.time.LocalDate echeanceReponse;
    private String moteur;
    @Column(length = 500)
    private String motsCles;
    @Column(length = 500)
    private String outilsUtilises;

    protected Reclamation() { }

    public Reclamation(String auteur, String texte, LocalDateTime recueLe, Analyse a) {
        this.auteur = auteur;
        this.texte = texte;
        this.recueLe = recueLe;
        this.categorie = a.categorie();
        this.gravite = a.gravite();
        this.sentiment = a.sentiment();
        this.resume = a.resume();
        this.reponseProposee = a.reponseProposee();
        this.actionSuivante = a.actionSuivante();
        this.numeroContrat = a.numeroContrat();
        this.echeanceAccuseReception = a.echeanceAccuseReception();
        this.echeanceReponse = a.echeanceReponse();
        this.moteur = a.moteur();
        this.motsCles = String.join(", ", a.motsCles());
        this.outilsUtilises = String.join(", ", a.outilsUtilises());
    }

    public Long getId() { return id; }
    public LocalDateTime getRecueLe() { return recueLe; }
    public String getAuteur() { return auteur; }
    public String getTexte() { return texte; }
    public Categorie getCategorie() { return categorie; }
    public Gravite getGravite() { return gravite; }
    public Sentiment getSentiment() { return sentiment; }
    public String getResume() { return resume; }
    public String getReponseProposee() { return reponseProposee; }
    public String getActionSuivante() { return actionSuivante; }
    public String getNumeroContrat() { return numeroContrat; }
    public java.time.LocalDate getEcheanceAccuseReception() { return echeanceAccuseReception; }
    public java.time.LocalDate getEcheanceReponse() { return echeanceReponse; }
    public String getMoteur() { return moteur; }
    public String getMotsCles() { return motsCles; }
    public String getOutilsUtilises() { return outilsUtilises; }
}
