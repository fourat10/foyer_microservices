package tn.fst.foyer.etudiant.exception;

/** Identifiant inconnu : HTTP 404. */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
