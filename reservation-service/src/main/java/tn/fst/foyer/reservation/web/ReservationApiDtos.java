package tn.fst.foyer.reservation.web;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.axonframework.eventhandling.DomainEventMessage;
import tn.fst.foyer.reservation.client.ChambreDto;
import tn.fst.foyer.reservation.client.EtudiantDto;

import java.time.Instant;

/** Corps des requêtes et réponses REST de reservation-service. */
public final class ReservationApiDtos {

    private ReservationApiDtos() {
    }

    /** @param anneeUniversitaire année de début (2026 pour 2026-2027) ; l'année en cours si absente */
    public record ReservationRequest(
            @NotNull Long idChambre,
            @NotBlank @Pattern(regexp = "\\d{8}", message = "le CIN contient exactement 8 chiffres") String cinEtudiant,
            @Min(2000) @Max(2100) Integer anneeUniversitaire) {
    }

    public record ReservationConfirmee(String reservationId, String anneeUniversitaire, ChambreDto chambre,
                                       EtudiantDto etudiant) {
    }

    /** @param servieParInstance instance de chambre-service qui a répondu (équilibrage de charge) */
    public record Disponibilite(Long idChambre, Long numeroChambre, String typeChambre, int capacite,
                                String anneeUniversitaire, int placesOccupees, int placesRestantes,
                                String servieParInstance, String source) {
    }

    /** Un événement de l'event store : l'historique complet d'une réservation. */
    public record Evenement(long numero, String type, Instant date, Object donnees) {

        public static Evenement of(DomainEventMessage<?> message) {
            return new Evenement(message.getSequenceNumber(), message.getPayloadType().getSimpleName(),
                    message.getTimestamp(), message.getPayload());
        }
    }
}
