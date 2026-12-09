package tn.fst.foyer.chambre.chaos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ResponseStatus;
import tn.fst.foyer.chambre.dto.ChambreDtos.ChambreResponse;

/**
 * Pannes simulées sur CETTE instance, pour démontrer la résilience de reservation-service :
 * latence (défaillance de temps de réponse), réponses corrompues (réponses incorrectes) et erreur 500.
 * Réglées par l'API /api/chaos (voir ChaosController), seulement si chaos.enabled=true.
 */
@Component
public class Chaos {

    private static final Logger log = LoggerFactory.getLogger(Chaos.class);

    private volatile long latenceMs;
    private volatile boolean reponsesCorrompues;
    private volatile boolean erreurServeur;

    /** Appelé avant de répondre à GET /api/chambres/{id}. */
    public void avantReponse() {
        if (latenceMs > 0) {
            log.warn("Chaos : latence simulée de {} ms", latenceMs);
            try {
                Thread.sleep(latenceMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        if (erreurServeur) {
            log.warn("Chaos : erreur 500 simulée");
            throw new PanneSimuleeException();
        }
    }

    /** Renvoie une chambre incohérente (type absent, capacité -1) si les réponses corrompues sont activées. */
    public ChambreResponse corrompre(ChambreResponse chambre) {
        if (!reponsesCorrompues) {
            return chambre;
        }
        log.warn("Chaos : réponse corrompue pour la chambre {}", chambre.idChambre());
        return new ChambreResponse(chambre.idChambre(), chambre.numeroChambre(), null, -1, chambre.idBloc(),
                chambre.instance());
    }

    public Etat configurer(long latenceMs, boolean reponsesCorrompues, boolean erreurServeur) {
        this.latenceMs = Math.max(0, latenceMs);
        this.reponsesCorrompues = reponsesCorrompues;
        this.erreurServeur = erreurServeur;
        return etat();
    }

    public Etat etat() {
        return new Etat(latenceMs, reponsesCorrompues, erreurServeur);
    }

    public record Etat(long latenceMs, boolean reponsesCorrompues, boolean erreurServeur) {
    }

    @ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR, reason = "Panne simulée (chaos)")
    public static class PanneSimuleeException extends RuntimeException {
        PanneSimuleeException() {
            super("Panne simulée (chaos)");
        }
    }
}
