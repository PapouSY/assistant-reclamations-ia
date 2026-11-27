package com.sidysy.reclamations.donnees;

import com.sidysy.reclamations.domaine.Reclamation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReclamationRepository extends JpaRepository<Reclamation, Long> {
    List<Reclamation> findTop50ByOrderByRecueLeDesc();
    long countByAuteurIgnoreCase(String auteur);
}
