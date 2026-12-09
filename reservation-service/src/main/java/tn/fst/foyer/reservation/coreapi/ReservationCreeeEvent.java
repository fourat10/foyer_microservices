package tn.fst.foyer.reservation.coreapi;

/** Événement (fait passé, immuable) : la réservation d'une chambre pour une année a été ouverte. */
public record ReservationCreeeEvent(String reservationId, Long idChambre, int capacite, int anneeUniversitaire) {
}
