package tn.fst.foyer.reservation.coreapi;

import java.util.List;

/** Réservation telle que la lit le côté requête (vue MySQL). */
public record ReservationDto(
        String reservationId,
        Long idChambre,
        int anneeUniversitaire,
        int capacite,
        List<String> etudiants,
        int placesRestantes,
        boolean complete,
        String derniereMiseAJour) {
}
