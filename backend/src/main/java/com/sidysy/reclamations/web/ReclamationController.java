package com.sidysy.reclamations.web;

import com.sidysy.reclamations.domaine.Analyse;
import com.sidysy.reclamations.domaine.Reclamation;
import com.sidysy.reclamations.donnees.ReclamationRepository;
import com.sidysy.reclamations.ia.AnalyseurClaude;
import com.sidysy.reclamations.ia.AnalyseurReclamation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ReclamationController {

    public record NouvelleReclamation(@Size(max = 120) String auteur, @NotBlank @Size(min = 20, max = 4000) String texte) { }

    public record Exemple(String titre, String auteur, String texte) { }

    private final AnalyseurReclamation analyseur;
    private final ReclamationRepository reclamations;
    private final Clock horloge;

    public ReclamationController(AnalyseurReclamation analyseur, ReclamationRepository reclamations, Clock horloge) {
        this.analyseur = analyseur;
        this.reclamations = reclamations;
        this.horloge = horloge;
    }

    @GetMapping("/statut")
    public Map<String, String> statut() {
        return Map.of("moteur", analyseur.moteur(), "modele", analyseur instanceof AnalyseurClaude c ? c.modele() : "règles (mots-clés)");
    }

    @PostMapping("/reclamations")
    @ResponseStatus(HttpStatus.CREATED)
    public Reclamation analyser(@Valid @RequestBody NouvelleReclamation demande) {
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        Analyse analyse = analyseur.analyser(demande.auteur(), demande.texte(), maintenant.toLocalDate());
        return reclamations.save(new Reclamation(demande.auteur(), demande.texte(), maintenant, analyse));
    }

    @GetMapping("/reclamations")
    public List<Reclamation> lister() {
        return reclamations.findTop50ByOrderByRecueLeDesc();
    }

    @GetMapping("/exemples")
    public List<Exemple> exemples() {
        return List.of(
                new Exemple("Sinistre auto bloqué", "Mme Diallo",
                        "Bonjour, mon véhicule (contrat AUTO-2024-00123) est au garage depuis 3 semaines après un accident. L'expert n'est toujours pas passé et je suis sans voiture pour aller travailler. C'est inadmissible, sans réponse sous 8 jours je saisirai le médiateur."),
                new Exemple("Remboursement dentaire", "Mme Bernard",
                        "Bonjour, j'ai envoyé ma facture de soins dentaires il y a deux mois (contrat SANTE-2025-01011) et je n'ai reçu qu'un remboursement partiel sans explication. Pouvez-vous me dire ce qui a été pris en compte ? Merci."),
                new Exemple("Dégât des eaux", "M. Ndiaye",
                        "Suite à une fuite chez mon voisin, mon appartement est inhabitable depuis 10 jours (contrat HAB-2022-00789). J'ai relancé trois fois votre service, aucune réponse. Je suis très déçu."),
                new Exemple("Hausse de cotisation", "M. Martin",
                        "Je constate une augmentation de 18 % de ma cotisation auto (AUTO-2023-00456) sans aucun sinistre. Je souhaite une explication, faute de quoi j'envisage la résiliation."));
    }
}
