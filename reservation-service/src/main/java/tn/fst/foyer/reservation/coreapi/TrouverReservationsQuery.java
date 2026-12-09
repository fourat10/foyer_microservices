package tn.fst.foyer.reservation.coreapi;

/** Requête : les réservations, filtrées si besoin par étudiant, année et chambre (réponse : ListeReservations). */
public record TrouverReservationsQuery(String cinEtudiant, Integer anneeUniversitaire, Long idChambre) {
}
