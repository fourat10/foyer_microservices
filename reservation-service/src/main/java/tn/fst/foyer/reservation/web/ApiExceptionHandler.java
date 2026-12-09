package tn.fst.foyer.reservation.web;

import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.common.AxonException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.axonframework.queryhandling.QueryExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tn.fst.foyer.reservation.exception.ConflitException;
import tn.fst.foyer.reservation.exception.RessourceIntrouvableException;
import tn.fst.foyer.reservation.exception.ServiceIndisponibleException;

/** Transforme les exceptions en réponses HTTP claires (format standard ProblemDetail, RFC 9457). */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /** Rate Limiter : plus de 5 requêtes dans la même seconde. */
    @ExceptionHandler(RequestNotPermitted.class)
    ResponseEntity<ProblemDetail> tropDeRequetes(RequestNotPermitted e) {
        ProblemDetail probleme = probleme(HttpStatus.TOO_MANY_REQUESTS, "Trop de requêtes",
                "Limite de 5 requêtes par seconde atteinte, réessayez dans un instant");
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).header(HttpHeaders.RETRY_AFTER, "1").body(probleme);
    }

    /**
     * Erreur levée en traitant une commande (dans l'agrégat) : le code métier voyage dans "details".
     * Sans code : la réservation n'existe pas (agrégat introuvable) ou une erreur technique.
     */
    @ExceptionHandler(CommandExecutionException.class)
    ProblemDetail commandeRefusee(CommandExecutionException e) {
        String code = e.getDetails().map(String::valueOf).orElse(null);
        if (code != null) {
            ProblemDetail probleme = probleme(HttpStatus.CONFLICT, "Règle métier non respectée", e.getMessage());
            probleme.setProperty("code", code);
            return probleme;
        }
        if (agregatIntrouvable(e)) {
            return probleme(HttpStatus.NOT_FOUND, "Réservation introuvable", "Aucune réservation avec cet identifiant");
        }
        log.error("Commande en échec", e);
        return probleme(HttpStatus.SERVICE_UNAVAILABLE, "Commande non traitée", e.getMessage());
    }

    /** Via Axon Server, l'AggregateNotFoundException arrive sous forme de message dans une exception distante. */
    private static boolean agregatIntrouvable(Throwable erreur) {
        for (Throwable cause = erreur; cause != null; cause = cause.getCause()) {
            String message = String.valueOf(cause.getMessage());
            if (cause instanceof AggregateNotFoundException || message.contains("AggregateNotFoundException")
                    || message.contains("not found in the event store")) {
                return true;
            }
        }
        return false;
    }

    /** Une requête a échoué dans la projection : le plus souvent, la base de la vue de lecture ne répond pas. */
    @ExceptionHandler(QueryExecutionException.class)
    ProblemDetail requeteEnEchec(QueryExecutionException e) {
        log.error("Requête en échec : {}", e.getMessage());
        return probleme(HttpStatus.SERVICE_UNAVAILABLE, "Lecture impossible",
                "La vue des réservations ne répond pas (base de données indisponible ?) : " + e.getMessage());
    }

    /** Axon Server injoignable, aucun gestionnaire de commande ou de requête disponible... */
    @ExceptionHandler(AxonException.class)
    ProblemDetail axonIndisponible(AxonException e) {
        log.error("Erreur Axon : {}", e.getMessage());
        return probleme(HttpStatus.SERVICE_UNAVAILABLE, "Axon Server indisponible",
                "Commandes et requêtes momentanément impossibles : " + e.getMessage());
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    ProblemDetail introuvable(RessourceIntrouvableException e) {
        return probleme(HttpStatus.NOT_FOUND, "Ressource introuvable", e.getMessage());
    }

    @ExceptionHandler(ConflitException.class)
    ProblemDetail conflit(ConflitException e) {
        return probleme(HttpStatus.CONFLICT, "Règle métier non respectée", e.getMessage());
    }

    /** Résultat de la méthode de repli : le service appelé ne répond pas, même après les réessais. */
    @ExceptionHandler(ServiceIndisponibleException.class)
    ProblemDetail serviceIndisponible(ServiceIndisponibleException e) {
        ProblemDetail probleme = probleme(HttpStatus.SERVICE_UNAVAILABLE, "Service dépendant indisponible",
                e.getMessage());
        probleme.setProperty("service", e.getService());
        probleme.setProperty("cause", e.getCause() == null ? null : e.getCause().getClass().getSimpleName());
        return probleme;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail donneesInvalides(MethodArgumentNotValidException e) {
        ProblemDetail probleme = probleme(HttpStatus.BAD_REQUEST, "Données invalides", "Corrigez les champs indiqués");
        probleme.setProperty("erreurs", e.getBindingResult().getFieldErrors().stream()
                .map(erreur -> erreur.getField() + " : " + erreur.getDefaultMessage())
                .toList());
        return probleme;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail integrite(DataIntegrityViolationException e) {
        return probleme(HttpStatus.CONFLICT, "Contrainte d'intégrité",
                "Les données violent une contrainte de la base (valeur déjà utilisée ?)");
    }

    /** Défaillance d'une dépendance externe : la base de données ne répond pas. */
    @ExceptionHandler({CannotCreateTransactionException.class, DataAccessException.class})
    ProblemDetail baseIndisponible(Exception e) {
        log.error("Base de données indisponible : {}", e.getMessage());
        return probleme(HttpStatus.SERVICE_UNAVAILABLE, "Base de données indisponible",
                "Le service ne peut pas joindre sa base de données, réessayez dans quelques instants");
    }

    static ProblemDetail probleme(HttpStatus statut, String titre, String detail) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(statut, detail);
        probleme.setTitle(titre);
        return probleme;
    }
}
