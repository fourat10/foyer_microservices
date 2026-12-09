package tn.fst.foyer.reservation.web;

import org.axonframework.queryhandling.QueryExecutionException;
import tn.fst.foyer.reservation.exception.RessourceIntrouvableException;
import tn.fst.foyer.reservation.query.ReservationProjection;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/** Attend la réponse d'une requête Axon et rend lisibles ses erreurs. */
final class Requetes {

    private Requetes() {
    }

    static <R> R attendre(CompletableFuture<R> reponse) {
        try {
            return reponse.join();
        } catch (CompletionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof QueryExecutionException requete
                    && requete.getDetails().filter(ReservationProjection.INTROUVABLE::equals).isPresent()) {
                throw new RessourceIntrouvableException(requete.getMessage());
            }
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw e;
        }
    }
}
