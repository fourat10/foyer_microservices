package tn.fst.foyer.reservation.coreapi;

/** Événement : un étudiant a obtenu une place dans la réservation. */
public record EtudiantAjouteEvent(String reservationId, String cinEtudiant) {
}
