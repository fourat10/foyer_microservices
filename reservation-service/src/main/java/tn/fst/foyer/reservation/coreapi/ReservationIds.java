package tn.fst.foyer.reservation.coreapi;

import java.time.LocalDate;
import java.time.Month;

/** Identifiant d'une réservation et année universitaire. */
public final class ReservationIds {

    private ReservationIds() {
    }

    /** Une réservation par chambre et par année : "12-2026" = chambre 12, année 2026-2027. */
    public static String reservationId(Long idChambre, int anneeUniversitaire) {
        return idChambre + "-" + anneeUniversitaire;
    }

    /** Année de début de l'année universitaire en cours (de septembre 2026 à août 2027 : 2026). */
    public static int anneeUniversitaireCourante() {
        LocalDate aujourdhui = LocalDate.now();
        return aujourdhui.getMonthValue() >= Month.SEPTEMBER.getValue() ? aujourdhui.getYear() : aujourdhui.getYear() - 1;
    }

    public static String libelle(int anneeUniversitaire) {
        return anneeUniversitaire + "-" + (anneeUniversitaire + 1);
    }
}
