package tn.fst.foyer.reservation.web;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.foyer.reservation.client.ChambreDto;
import tn.fst.foyer.reservation.client.EtudiantDto;
import tn.fst.foyer.reservation.client.ServicesDistants;
import tn.fst.foyer.reservation.coreapi.AnnulerPlaceCommand;
import tn.fst.foyer.reservation.coreapi.ListeReservations;
import tn.fst.foyer.reservation.coreapi.ReservationIds;
import tn.fst.foyer.reservation.coreapi.ReserverPlaceCommand;
import tn.fst.foyer.reservation.coreapi.TrouverReservationsQuery;
import tn.fst.foyer.reservation.exception.ConflitException;
import tn.fst.foyer.reservation.web.ReservationApiDtos.ReservationConfirmee;
import tn.fst.foyer.reservation.web.ReservationApiDtos.ReservationRequest;

import java.net.URI;
import java.util.concurrent.TimeUnit;

/** Côté commande (écriture) : envoie des commandes à l'agrégat par le CommandGateway. */
@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Réservations : commandes (écriture)")
public class ReservationCommandController {

    /** Sans réponse d'Axon dans ce délai : HTTP 503 plutôt qu'une requête bloquée indéfiniment. */
    private static final long DELAI_COMMANDE_S = 15;

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;
    private final ServicesDistants servicesDistants;

    public ReservationCommandController(CommandGateway commandGateway, QueryGateway queryGateway,
                                        ServicesDistants servicesDistants) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
        this.servicesDistants = servicesDistants;
    }

    @PostMapping
    @RateLimiter(name = "reservationApi") // 5 requêtes par seconde au plus, sinon HTTP 429
    @Operation(summary = "Réserver une place : chambre et étudiant vérifiés (appels résilients), puis commande envoyée")
    public ResponseEntity<ReservationConfirmee> reserver(@Valid @RequestBody ReservationRequest requete) {
        int annee = requete.anneeUniversitaire() != null
                ? requete.anneeUniversitaire() : ReservationIds.anneeUniversitaireCourante();
        ChambreDto chambre = servicesDistants.chambre(requete.idChambre());
        EtudiantDto etudiant = servicesDistants.etudiant(requete.cinEtudiant());
        String reservationId = ReservationIds.reservationId(chambre.idChambre(), annee);
        verifierAucuneAutreChambre(etudiant.cin(), annee, reservationId);

        // L'agrégat vérifie les règles de la chambre (complète, déjà réservée) et publie les événements
        commandGateway.sendAndWait(new ReserverPlaceCommand(reservationId, chambre.idChambre(), chambre.capacite(),
                annee, etudiant.cin()), DELAI_COMMANDE_S, TimeUnit.SECONDS);

        return ResponseEntity.created(URI.create("/api/reservations/" + reservationId))
                .body(new ReservationConfirmee(reservationId, ReservationIds.libelle(annee), chambre, etudiant));
    }

    @DeleteMapping("/{reservationId}/etudiants/{cinEtudiant}")
    @Operation(summary = "Annuler la place d'un étudiant")
    public ResponseEntity<Void> annuler(@PathVariable String reservationId, @PathVariable String cinEtudiant) {
        commandGateway.sendAndWait(new AnnulerPlaceCommand(reservationId, cinEtudiant), DELAI_COMMANDE_S,
                TimeUnit.SECONDS);
        return ResponseEntity.noContent().build();
    }

    /**
     * Règle sur plusieurs agrégats (un étudiant n'a qu'une chambre par année) : un agrégat ne voit que sa chambre,
     * on la vérifie donc dans la vue de lecture (cohérence à terme : deux demandes simultanées pourraient passer).
     */
    private void verifierAucuneAutreChambre(String cin, int annee, String reservationId) {
        ListeReservations existantes = Requetes.attendre(queryGateway.query(
                new TrouverReservationsQuery(cin, annee, null), ResponseTypes.instanceOf(ListeReservations.class)));
        existantes.reservations().stream()
                .filter(reservation -> !reservation.reservationId().equals(reservationId))
                .findFirst()
                .ifPresent(autre -> {
                    throw new ConflitException("L'étudiant " + cin + " a déjà une place pour l'année "
                            + ReservationIds.libelle(annee) + " (réservation " + autre.reservationId() + ")");
                });
    }
}
