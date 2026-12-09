package tn.fst.foyer.reservation.coreapi;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Commande : un étudiant demande une place dans une chambre pour une année universitaire.
 * La réservation (agrégat) est identifiée par "idChambre-année" ; elle est créée au premier étudiant.
 *
 * @param capacite nombre de places de la chambre (lu dans chambre-service avant d'envoyer la commande)
 */
public record ReserverPlaceCommand(
        @TargetAggregateIdentifier String reservationId,
        Long idChambre,
        int capacite,
        int anneeUniversitaire,
        String cinEtudiant) {
}
