package tn.fst.foyer.reservation.coreapi;

/** Événement : la place d'un étudiant a été annulée. */
public record EtudiantRetireEvent(String reservationId, String cinEtudiant) {
}
