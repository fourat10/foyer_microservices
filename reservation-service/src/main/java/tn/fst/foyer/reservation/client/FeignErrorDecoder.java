package tn.fst.foyer.reservation.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;
import tn.fst.foyer.reservation.exception.RessourceIntrouvableException;

import java.io.IOException;
import java.io.InputStream;

/**
 * Un 404 du service appelé devient une RessourceIntrouvableException (erreur métier, ni réessayée ni comptée
 * par le circuit breaker). Les autres erreurs gardent le comportement par défaut de Feign.
 */
public class FeignErrorDecoder implements ErrorDecoder {

    private static final ObjectMapper JSON = new ObjectMapper();

    private final ErrorDecoder parDefaut = new ErrorDecoder.Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        if (response.status() == 404) {
            return new RessourceIntrouvableException(detail(response, "Ressource introuvable (" + methodKey + ")"));
        }
        return parDefaut.decode(methodKey, response);
    }

    /** Message "detail" du ProblemDetail renvoyé par le service appelé, s'il existe. */
    private static String detail(Response response, String parDefaut) {
        if (response.body() == null) {
            return parDefaut;
        }
        try (InputStream corps = response.body().asInputStream()) {
            JsonNode detail = JSON.readTree(corps).get("detail");
            return detail != null ? detail.asText() : parDefaut;
        } catch (IOException | RuntimeException e) {
            return parDefaut;
        }
    }
}
