package tn.fst.foyer.reservation.coreapi;

import java.util.List;

/**
 * Réponse d'une requête qui renvoie plusieurs réservations.
 * L'enveloppe garde le type des éléments quand la réponse est sérialisée en JSON pour passer par Axon Server.
 */
public record ListeReservations(List<ReservationDto> reservations) {
}
