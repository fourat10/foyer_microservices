package tn.fst.foyer.reservation.exception;

/** Un service appelé ne répond pas, même après les réessais (ou circuit ouvert) : HTTP 503. */
public class ServiceIndisponibleException extends RuntimeException {

    private final String service;

    public ServiceIndisponibleException(String service, String message, Throwable cause) {
        super(service + " indisponible : " + message, cause);
        this.service = service;
    }

    public String getService() {
        return service;
    }
}
