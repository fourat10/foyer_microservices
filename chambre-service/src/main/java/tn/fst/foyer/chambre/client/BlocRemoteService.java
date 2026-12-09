package tn.fst.foyer.chambre.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.fst.foyer.chambre.exception.RessourceIntrouvableException;
import tn.fst.foyer.chambre.exception.ServiceIndisponibleException;

/**
 * Appel résilient vers foyer-service (configuration : config-repo/chambre-service.yml, instance "blocService").
 * Ordre des aspects Resilience4j : Retry( CircuitBreaker( appel ) ).
 * Le repli (fallback) est sur @Retry, la couche extérieure : il n'intervient qu'après les réessais.
 */
@Service
public class BlocRemoteService {

    private static final Logger log = LoggerFactory.getLogger(BlocRemoteService.class);

    private final BlocClient client;

    public BlocRemoteService(BlocClient client) {
        this.client = client;
    }

    @Retry(name = "blocService", fallbackMethod = "blocIndisponible")
    @CircuitBreaker(name = "blocService")
    public BlocDto bloc(Long idBloc) {
        return client.bloc(idBloc);
    }

    /** 404 : le bloc n'existe pas. C'est une réponse métier, on la transmet telle quelle. */
    BlocDto blocIndisponible(Long idBloc, RessourceIntrouvableException introuvable) {
        throw introuvable;
    }

    /** Toute autre erreur (service arrêté, délai dépassé, circuit ouvert) : impossible de vérifier le bloc. */
    BlocDto blocIndisponible(Long idBloc, Throwable cause) {
        log.warn("Repli : foyer-service ne répond pas pour le bloc {} ({})", idBloc, cause.toString());
        throw new ServiceIndisponibleException("foyer-service",
                "impossible de vérifier le bloc " + idBloc + ", réessayez dans quelques instants", cause);
    }
}
