package tn.fst.foyer.reservation.query;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryExecutionException;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import tn.fst.foyer.reservation.coreapi.EtudiantAjouteEvent;
import tn.fst.foyer.reservation.coreapi.EtudiantRetireEvent;
import tn.fst.foyer.reservation.coreapi.ListeReservations;
import tn.fst.foyer.reservation.coreapi.ReservationCreeeEvent;
import tn.fst.foyer.reservation.coreapi.ReservationDto;
import tn.fst.foyer.reservation.coreapi.TrouverReservationQuery;
import tn.fst.foyer.reservation.coreapi.TrouverReservationsQuery;

import java.time.Instant;

/**
 * Projecteur (côté requête).
 * - @EventHandler : reçoit les événements d'Axon Server et met à jour la vue MySQL (cohérence à terme).
 *   Axon mémorise la position du dernier événement traité (table token_entry) : rien n'est perdu ni traité deux fois.
 * - @QueryHandler : répond aux requêtes envoyées par le QueryGateway, sans jamais toucher à l'agrégat.
 */
@Component
@ProcessingGroup("reservations")
public class ReservationProjection {

    public static final String INTROUVABLE = "INTROUVABLE";

    private final ReservationVueRepository vues;

    public ReservationProjection(ReservationVueRepository vues) {
        this.vues = vues;
    }

    @EventHandler
    public void on(ReservationCreeeEvent evenement, @Timestamp Instant date) {
        vues.save(new ReservationVue(evenement.reservationId(), evenement.idChambre(),
                evenement.anneeUniversitaire(), evenement.capacite(), date));
    }

    @EventHandler
    public void on(EtudiantAjouteEvent evenement, @Timestamp Instant date) {
        vues.findById(evenement.reservationId()).ifPresent(vue -> {
            vue.ajouter(evenement.cinEtudiant(), date);
            vues.save(vue);
        });
    }

    @EventHandler
    public void on(EtudiantRetireEvent evenement, @Timestamp Instant date) {
        vues.findById(evenement.reservationId()).ifPresent(vue -> {
            vue.retirer(evenement.cinEtudiant(), date);
            vues.save(vue);
        });
    }

    /** Avant de rejouer les événements depuis le début, on vide la vue. */
    @ResetHandler
    public void reinitialiser() {
        vues.deleteAll();
    }

    @QueryHandler
    public ListeReservations handle(TrouverReservationsQuery requete) {
        return new ListeReservations(vues.rechercher(requete.cinEtudiant(), requete.anneeUniversitaire(),
                requete.idChambre()).stream().map(ReservationVue::toDto).toList());
    }

    @QueryHandler
    public ReservationDto handle(TrouverReservationQuery requete) {
        return vues.findById(requete.reservationId())
                .map(ReservationVue::toDto)
                .orElseThrow(() -> new QueryExecutionException(
                        "Aucune réservation " + requete.reservationId(), null, INTROUVABLE));
    }
}
