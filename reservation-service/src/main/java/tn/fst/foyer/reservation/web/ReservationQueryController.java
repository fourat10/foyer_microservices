package tn.fst.foyer.reservation.web;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.axonframework.config.EventProcessingConfiguration;
import org.axonframework.eventhandling.StreamingEventProcessor;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.foyer.reservation.client.ChambreDto;
import tn.fst.foyer.reservation.client.ServicesDistants;
import tn.fst.foyer.reservation.coreapi.ListeReservations;
import tn.fst.foyer.reservation.coreapi.ReservationDto;
import tn.fst.foyer.reservation.coreapi.ReservationIds;
import tn.fst.foyer.reservation.coreapi.TrouverReservationQuery;
import tn.fst.foyer.reservation.coreapi.TrouverReservationsQuery;
import tn.fst.foyer.reservation.exception.RessourceIntrouvableException;
import tn.fst.foyer.reservation.web.ReservationApiDtos.Disponibilite;
import tn.fst.foyer.reservation.web.ReservationApiDtos.Evenement;

import java.util.List;
import java.util.Map;

/** Côté requête (lecture) : interroge la vue par le QueryGateway ; l'agrégat n'est jamais lu ici. */
@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Réservations : requêtes (lecture)")
public class ReservationQueryController {

    private final QueryGateway queryGateway;
    private final EventStore eventStore;
    private final EventProcessingConfiguration eventProcessing;
    private final ServicesDistants servicesDistants;

    public ReservationQueryController(QueryGateway queryGateway, EventStore eventStore,
                                      EventProcessingConfiguration eventProcessing, ServicesDistants servicesDistants) {
        this.queryGateway = queryGateway;
        this.eventStore = eventStore;
        this.eventProcessing = eventProcessing;
        this.servicesDistants = servicesDistants;
    }

    @GetMapping
    @Operation(summary = "Réservations, filtrées si besoin par CIN, année et chambre")
    public List<ReservationDto> lister(@RequestParam(required = false) String cin,
                                       @RequestParam(required = false) Integer annee,
                                       @RequestParam(required = false) Long idChambre) {
        return Requetes.attendre(queryGateway.query(new TrouverReservationsQuery(cin, annee, idChambre),
                ResponseTypes.instanceOf(ListeReservations.class))).reservations();
    }

    @GetMapping("/{reservationId}")
    public ReservationDto trouver(@PathVariable String reservationId) {
        return Requetes.attendre(queryGateway.query(new TrouverReservationQuery(reservationId),
                ResponseTypes.instanceOf(ReservationDto.class)));
    }

    @GetMapping("/{reservationId}/evenements")
    @Operation(summary = "Historique : les événements de la réservation, lus dans l'event store (Axon Server)")
    public List<Evenement> historique(@PathVariable String reservationId) {
        List<Evenement> evenements = eventStore.readEvents(reservationId).asStream().map(Evenement::of).toList();
        if (evenements.isEmpty()) {
            throw new RessourceIntrouvableException("Aucun événement pour la réservation " + reservationId);
        }
        return evenements;
    }

    @GetMapping("/chambres/{idChambre}/disponibilite")
    @RateLimiter(name = "reservationApi")
    @Operation(summary = "Places restantes d'une chambre (appel résilient à chambre-service, montre l'instance qui répond)")
    public Disponibilite disponibilite(@PathVariable Long idChambre, @RequestParam(required = false) Integer annee) {
        int anneeUniversitaire = annee != null ? annee : ReservationIds.anneeUniversitaireCourante();
        ChambreDto chambre = servicesDistants.chambre(idChambre);
        int occupees = Requetes.attendre(queryGateway.query(
                        new TrouverReservationsQuery(null, anneeUniversitaire, idChambre),
                        ResponseTypes.instanceOf(ListeReservations.class)))
                .reservations().stream().mapToInt(reservation -> reservation.etudiants().size()).sum();
        return new Disponibilite(idChambre, chambre.numeroChambre(), chambre.typeChambre(), chambre.capacite(),
                ReservationIds.libelle(anneeUniversitaire), occupees, Math.max(0, chambre.capacite() - occupees),
                chambre.instance(), chambre.source());
    }

    @PostMapping("/projections/rejouer")
    @Operation(summary = "Vider la vue de lecture puis la reconstruire en rejouant tous les événements")
    public ResponseEntity<Map<String, String>> rejouer() {
        StreamingEventProcessor processeur = eventProcessing
                .eventProcessor("reservations", StreamingEventProcessor.class)
                .orElseThrow(() -> new IllegalStateException("Processeur d'événements 'reservations' introuvable"));
        processeur.shutDown();
        processeur.resetTokens(); // appelle @ResetHandler, puis relit les événements depuis le premier
        processeur.start();
        return ResponseEntity.accepted().body(Map.of("message",
                "Vue de lecture vidée ; elle se reconstruit à partir des événements d'Axon Server"));
    }
}
