package tn.fst.foyer.reservation.coreapi;

/** Requête : une réservation par son identifiant (réponse : ReservationDto). */
public record TrouverReservationQuery(String reservationId) {
}
