package com.sidysy.reclamations.ia;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Délais de traitement des réclamations (recommandation ACPR 2022-R-01) :
 * accusé de réception sous 10 jours ouvrables, réponse sous 2 mois à compter de la réception.
 * Les jours fériés ne sont pas pris en compte dans cette démonstration.
 */
public final class DelaisReglementaires {

    private DelaisReglementaires() { }

    public static LocalDate accuseReception(LocalDate reception) {
        LocalDate d = reception;
        int ouvrables = 0;
        while (ouvrables < 10) {
            d = d.plusDays(1);
            if (d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY) ouvrables++;
        }
        return d;
    }

    public static LocalDate reponse(LocalDate reception) {
        return reception.plusMonths(2);
    }
}
