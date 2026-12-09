package tn.fst.foyer.universite.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.fst.foyer.universite.exception.RessourceIntrouvableException;
import tn.fst.foyer.universite.exception.ServiceIndisponibleException;

/**
 * Appel résilient vers foyer-service (config-repo/universite-service.yml, instance "foyerService").
 * Retry( CircuitBreaker( appel ) ) : le repli n'intervient qu'après les réessais.
 */
@Service
public class FoyerRemoteService {

    private static final Logger log = LoggerFactory.getLogger(FoyerRemoteService.class);

    private final FoyerClient client;

    public FoyerRemoteService(FoyerClient client) {
        this.client = client;
    }

    @Retry(name = "foyerService", fallbackMethod = "foyerIndisponible")
    @CircuitBreaker(name = "foyerService")
    public FoyerDto foyer(Long idFoyer) {
        return client.foyer(idFoyer);
    }

    /** 404 : le foyer n'existe pas (réponse métier transmise telle quelle). */
    FoyerDto foyerIndisponible(Long idFoyer, RessourceIntrouvableException introuvable) {
        throw introuvable;
    }

    /** Service arrêté, délai dépassé, circuit ouvert... */
    FoyerDto foyerIndisponible(Long idFoyer, Throwable cause) {
        log.warn("Repli : foyer-service ne répond pas pour le foyer {} ({})", idFoyer, cause.toString());
        throw new ServiceIndisponibleException("foyer-service",
                "impossible de lire le foyer " + idFoyer + ", réessayez dans quelques instants", cause);
    }
}
