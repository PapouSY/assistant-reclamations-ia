package com.sidysy.reclamations;

import com.sidysy.reclamations.domaine.*;
import com.sidysy.reclamations.donnees.ContratRepository;
import com.sidysy.reclamations.ia.AnalyseurRegles;
import com.sidysy.reclamations.ia.DelaisReglementaires;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class AnalyseurReglesTest {

    private final AnalyseurRegles analyseur = new AnalyseurRegles(new ContratRepository());
    private final LocalDate vendredi = LocalDate.of(2026, 11, 27);

    @Test
    void sinistreAutoUrgentEtMenaceDeMediateurEstCritique() {
        Analyse a = analyseur.analyser("Mme Diallo", "Mon véhicule AUTO-2024-00123 est au garage, je suis sans voiture. Inadmissible, je saisirai le médiateur.", vendredi);
        assertThat(a.categorie()).isEqualTo(Categorie.SINISTRE_AUTO);
        assertThat(a.gravite()).isEqualTo(Gravite.CRITIQUE);
        assertThat(a.numeroContrat()).isEqualTo("AUTO-2024-00123");
        assertThat(a.outilsUtilises()).contains("rechercher_contrat", "calculer_delais_reglementaires");
    }

    @Test
    void contratResilieRelèveLaGravite() {
        Analyse a = analyseur.analyser("M. Petit", "Accident de voiture, contrat AUTO-2021-01213, merci de me rembourser.", vendredi);
        assertThat(a.gravite()).isEqualTo(Gravite.ELEVEE);
        assertThat(a.resume()).contains("résilié");
    }

    @Test
    void demandeCalmeEstDeFaibleGravite() {
        Analyse a = analyseur.analyser("Mme Bernard", "Pouvez-vous m'expliquer le remboursement de mes soins dentaires ? Merci.", vendredi);
        assertThat(a.categorie()).isEqualTo(Categorie.SANTE_REMBOURSEMENT);
        assertThat(a.gravite()).isEqualTo(Gravite.FAIBLE);
        assertThat(a.sentiment()).isEqualTo(Sentiment.NEUTRE);
    }

    @Test
    void delaisAcprDixJoursOuvrablesEtDeuxMois() {
        assertThat(DelaisReglementaires.accuseReception(vendredi)).isEqualTo(LocalDate.of(2026, 12, 11));
        assertThat(DelaisReglementaires.reponse(vendredi)).isEqualTo(LocalDate.of(2027, 1, 27));
    }
}
