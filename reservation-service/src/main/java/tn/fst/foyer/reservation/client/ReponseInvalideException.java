package tn.fst.foyer.reservation.client;

/**
 * Le service appelé a répondu, mais avec des données incohérentes (défaillance "réponses incorrectes").
 * Traitée comme une panne : réessayée, comptée par le circuit breaker, puis méthode de repli.
 */
public class ReponseInvalideException extends RuntimeException {

    public ReponseInvalideException(String message) {
        super(message);
    }
}
