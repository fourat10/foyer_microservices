package tn.fst.foyer.reservation.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.fst.foyer.reservation.exception.RessourceIntrouvableException;
import tn.fst.foyer.reservation.exception.ServiceIndisponibleException;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Appels résilients vers chambre-service et etudiant-service (config-repo/reservation-service.yml).
 *
 * Ordre des aspects Resilience4j : Retry( CircuitBreaker( appel ) )
 * 1. l'appel échoue (service arrêté, plus de 5 s, erreur 500, réponse incohérente) : le circuit breaker le compte ;
 * 2. Retry réessaie (3 tentatives, 500 ms d'écart) - avec 2 instances, le load balancer essaie l'autre ;
 * 3. trop d'échecs : le circuit s'ouvre et refuse les appels pendant 10 s (CallNotPermittedException, sans réessai) ;
 * 4. la méthode de repli (fallbackMethod, sur @Retry, la couche extérieure) répond avec la dernière donnée valide
 *    connue (cache local), ou lève ServiceIndisponibleException (HTTP 503) s'il n'y en a pas.
 */
@Service
public class ServicesDistants {

    private static final Logger log = LoggerFactory.getLogger(ServicesDistants.class);

    private final ChambreClient chambres;
    private final EtudiantClient etudiants;

    /** Dernières réponses valides, utilisées par les méthodes de repli. */
    private final Map<Long, ChambreDto> chambresConnues = new ConcurrentHashMap<>();
    private final Map<String, EtudiantDto> etudiantsConnus = new ConcurrentHashMap<>();

    public ServicesDistants(ChambreClient chambres, EtudiantClient etudiants) {
        this.chambres = chambres;
        this.etudiants = etudiants;
    }

    @Retry(name = "chambreService", fallbackMethod = "chambreDeRepli")
    @CircuitBreaker(name = "chambreService")
    public ChambreDto chambre(Long idChambre) {
        ChambreDto chambre = chambres.chambre(idChambre);
        verifierChambre(chambre, idChambre);
        chambresConnues.put(idChambre, chambre);
        return chambre.avecSource("chambre-service");
    }

    @Retry(name = "etudiantService", fallbackMethod = "etudiantDeRepli")
    @CircuitBreaker(name = "etudiantService")
    public EtudiantDto etudiant(String cin) {
        EtudiantDto etudiant = etudiants.parCin(cin);
        verifierEtudiant(etudiant, cin);
        etudiantsConnus.put(cin, etudiant);
        return etudiant.avecSource("etudiant-service");
    }

    /** Réponses incorrectes : une chambre doit avoir le bon id, un type et 1 à 3 places. */
    static void verifierChambre(ChambreDto chambre, Long idDemande) {
        boolean coherente = chambre != null && idDemande.equals(chambre.idChambre()) && chambre.typeChambre() != null
                && chambre.capacite() != null && chambre.capacite() >= 1 && chambre.capacite() <= 3;
        if (!coherente) {
            throw new ReponseInvalideException("chambre-service a renvoyé une chambre incohérente : " + chambre);
        }
    }

    static void verifierEtudiant(EtudiantDto etudiant, String cinDemande) {
        if (etudiant == null || !cinDemande.equals(etudiant.cin())) {
            throw new ReponseInvalideException("etudiant-service a renvoyé un étudiant incohérent : " + etudiant);
        }
    }

    // ---------------------------------------------------------------- méthodes de repli (fallback)

    /** 404 : la chambre n'existe pas. Réponse métier, ni panne ni repli. */
    ChambreDto chambreDeRepli(Long idChambre, RessourceIntrouvableException introuvable) {
        throw introuvable;
    }

    ChambreDto chambreDeRepli(Long idChambre, Throwable cause) {
        ChambreDto connue = chambresConnues.get(idChambre);
        if (connue != null) {
            log.warn("Repli : chambre {} lue dans le cache local ({})", idChambre, cause.toString());
            return connue.avecSource("cache local (repli : chambre-service indisponible)");
        }
        log.warn("Repli : chambre {} inconnue du cache, réservation impossible ({})", idChambre, cause.toString());
        throw new ServiceIndisponibleException("chambre-service",
                "impossible de vérifier la chambre " + idChambre + ", réessayez dans quelques instants", cause);
    }

    EtudiantDto etudiantDeRepli(String cin, RessourceIntrouvableException introuvable) {
        throw introuvable;
    }

    EtudiantDto etudiantDeRepli(String cin, Throwable cause) {
        EtudiantDto connu = etudiantsConnus.get(cin);
        if (connu != null) {
            log.warn("Repli : étudiant {} lu dans le cache local ({})", cin, cause.toString());
            return connu.avecSource("cache local (repli : etudiant-service indisponible)");
        }
        throw new ServiceIndisponibleException("etudiant-service",
                "impossible de vérifier l'étudiant " + cin + ", réessayez dans quelques instants", cause);
    }
}
