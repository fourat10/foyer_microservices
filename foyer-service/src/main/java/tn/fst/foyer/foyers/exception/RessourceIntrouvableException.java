package tn.fst.foyer.foyers.exception;

/** Identifiant inconnu : HTTP 404. */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
