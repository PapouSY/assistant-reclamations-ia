package com.sidysy.reclamations.donnees;

import com.sidysy.reclamations.domaine.Contrat;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Référentiel de contrats fictifs, en mémoire (dans un vrai SI : appel au référentiel contrats). */
@Repository
public class ContratRepository {

    private final Map<String, Contrat> contrats = Stream.of(
            new Contrat("AUTO-2024-00123", "Mme Diallo", "Auto tous risques", "ACTIF", LocalDate.of(2024, 3, 1), 300),
            new Contrat("AUTO-2023-00456", "M. Martin", "Auto au tiers", "ACTIF", LocalDate.of(2023, 9, 15), 0),
            new Contrat("HAB-2022-00789", "M. Ndiaye", "Multirisque habitation", "ACTIF", LocalDate.of(2022, 1, 10), 150),
            new Contrat("SANTE-2025-01011", "Mme Bernard", "Complémentaire santé famille", "ACTIF", LocalDate.of(2025, 1, 1), 0),
            new Contrat("AUTO-2021-01213", "M. Petit", "Auto tous risques", "RESILIE", LocalDate.of(2021, 5, 20), 300)
    ).collect(Collectors.toUnmodifiableMap(Contrat::numero, Function.identity()));

    public Optional<Contrat> trouver(String numero) {
        return numero == null ? Optional.empty() : Optional.ofNullable(contrats.get(numero.trim().toUpperCase()));
    }
}
