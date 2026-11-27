package com.sidysy.reclamations.ia.outils;

import com.sidysy.reclamations.donnees.ContratRepository;
import com.sidysy.reclamations.donnees.ReclamationRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Accès des outils de l'agent aux services de l'application.
 * Les outils sont instanciés par le SDK à partir des arguments donnés par l'IA : ils ne peuvent pas recevoir
 * d'injection Spring. Les services sont donc posés ici au démarrage, et le suivi d'une analyse (outils appelés,
 * analyse enregistrée) est propre au fil d'exécution de la requête.
 */
public final class ContexteOutils {

    static volatile ContratRepository contrats;
    static volatile ReclamationRepository reclamations;

    private static final ThreadLocal<Suivi> SUIVI = ThreadLocal.withInitial(Suivi::new);

    private ContexteOutils() { }

    public static void initialiser(ContratRepository c, ReclamationRepository r) { contrats = c; reclamations = r; }

    public static Suivi demarrer() { Suivi s = new Suivi(); SUIVI.set(s); return s; }

    public static void terminer() { SUIVI.remove(); }

    static Suivi suivi() { return SUIVI.get(); }

    /** Ce que l'agent a fait pendant une analyse. */
    public static final class Suivi {
        public final List<String> outils = new ArrayList<>();
        public EnregistrerAnalyse analyse;
    }
}
