package tn.fst.foyer.reservation.coreapi;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Commande : libérer la place d'un étudiant dans une réservation. */
public record AnnulerPlaceCommand(@TargetAggregateIdentifier String reservationId, String cinEtudiant) {
}
