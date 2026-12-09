package tn.fst.foyer.universite.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tn.fst.foyer.universite.exception.ConflitException;
import tn.fst.foyer.universite.exception.RessourceIntrouvableException;
import tn.fst.foyer.universite.exception.ServiceIndisponibleException;

/** Transforme les exceptions en réponses HTTP claires (format standard ProblemDetail, RFC 9457). */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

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
