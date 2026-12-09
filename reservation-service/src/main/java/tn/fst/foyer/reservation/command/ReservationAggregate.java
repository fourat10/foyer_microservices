package tn.fst.foyer.reservation.command;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;
import tn.fst.foyer.reservation.coreapi.AnnulerPlaceCommand;
import tn.fst.foyer.reservation.coreapi.EtudiantAjouteEvent;
import tn.fst.foyer.reservation.coreapi.EtudiantRetireEvent;
import tn.fst.foyer.reservation.coreapi.ReservationCreeeEvent;
import tn.fst.foyer.reservation.coreapi.ReservationIds;
import tn.fst.foyer.reservation.coreapi.ReserverPlaceCommand;

import java.util.HashSet;
import java.util.Set;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * Agrégat Réservation (côté commande) : la logique métier d'une chambre pour une année universitaire.
 * - @CommandHandler : vérifie les règles, puis publie un événement avec apply(...) ;
 * - @EventSourcingHandler : seul endroit où l'état change. Au chargement, Axon rejoue tous les événements
 *   de la réservation (event sourcing) : l'état n'est stocké nulle part ailleurs que dans Axon Server.
 * Les règles violées lèvent une CommandExecutionException avec un code (details) transmis à l'appelant.
 */
@Aggregate
public class ReservationAggregate {

    @AggregateIdentifier
    private String reservationId;
    private Long idChambre;
    private int capacite;
    private int anneeUniversitaire;
    private final Set<String> etudiants = new HashSet<>();

    protected ReservationAggregate() {
        // requis par Axon : l'agrégat est créé vide puis reconstruit à partir de ses événements
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(ReserverPlaceCommand commande) {
        if (reservationId == null) {
            // Premier étudiant de cette chambre pour cette année : la réservation est ouverte
            apply(new ReservationCreeeEvent(commande.reservationId(), commande.idChambre(), commande.capacite(),
                    commande.anneeUniversitaire()));
        }
        if (etudiants.contains(commande.cinEtudiant())) {
            throw regleMetier("DEJA_RESERVEE",
                    "L'étudiant " + commande.cinEtudiant() + " a déjà une place dans cette chambre");
        }
        if (etudiants.size() >= capacite) {
            throw regleMetier("CHAMBRE_COMPLETE", "La chambre " + idChambre + " est complète pour l'année "
                    + ReservationIds.libelle(anneeUniversitaire) + " (" + capacite + " place(s))");
        }
        apply(new EtudiantAjouteEvent(reservationId, commande.cinEtudiant()));
    }

    @CommandHandler
    public void handle(AnnulerPlaceCommand commande) {
        if (!etudiants.contains(commande.cinEtudiant())) {
            throw regleMetier("ETUDIANT_ABSENT",
                    "L'étudiant " + commande.cinEtudiant() + " n'a pas de place dans la réservation " + reservationId);
        }
        apply(new EtudiantRetireEvent(reservationId, commande.cinEtudiant()));
    }

    @EventSourcingHandler
    void on(ReservationCreeeEvent evenement) {
        reservationId = evenement.reservationId();
        idChambre = evenement.idChambre();
        capacite = evenement.capacite();
        anneeUniversitaire = evenement.anneeUniversitaire();
    }

    @EventSourcingHandler
    void on(EtudiantAjouteEvent evenement) {
        etudiants.add(evenement.cinEtudiant());
    }

    @EventSourcingHandler
    void on(EtudiantRetireEvent evenement) {
        etudiants.remove(evenement.cinEtudiant());
    }

    private static CommandExecutionException regleMetier(String code, String message) {
        return new CommandExecutionException(message, null, code);
    }
}
