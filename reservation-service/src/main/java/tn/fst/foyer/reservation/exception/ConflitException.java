package tn.fst.foyer.reservation.exception;

/** Règle métier non respectée (nom déjà pris, capacité dépassée...) : HTTP 409. */
public class ConflitException extends RuntimeException {

    public ConflitException(String message) {
        super(message);
    }
}
