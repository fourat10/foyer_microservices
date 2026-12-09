package tn.fst.foyer.universite.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.foyer.universite.client.FoyerDto;
import tn.fst.foyer.universite.client.FoyerRemoteService;
import tn.fst.foyer.universite.dto.UniversiteDtos.UniversiteDetails;
import tn.fst.foyer.universite.dto.UniversiteDtos.UniversiteRequest;
import tn.fst.foyer.universite.dto.UniversiteDtos.UniversiteResponse;
import tn.fst.foyer.universite.entity.Universite;
import tn.fst.foyer.universite.exception.ConflitException;
import tn.fst.foyer.universite.exception.RessourceIntrouvableException;
import tn.fst.foyer.universite.exception.ServiceIndisponibleException;
import tn.fst.foyer.universite.repository.UniversiteRepository;

import java.util.List;

@Service
@Transactional
public class UniversiteService {

    private final UniversiteRepository universites;
    private final FoyerRemoteService foyers;

    public UniversiteService(UniversiteRepository universites, FoyerRemoteService foyers) {
        this.universites = universites;
        this.foyers = foyers;
    }

    @Transactional(readOnly = true)
    public List<UniversiteResponse> lister() {
        return universites.findAll().stream().map(UniversiteResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public UniversiteResponse trouver(Long idUniversite) {
        return UniversiteResponse.of(charger(idUniversite));
    }

    /** Université + son foyer. Si foyer-service est en panne, on répond quand même (mode dégradé). */
    @Transactional(readOnly = true)
    public UniversiteDetails details(Long idUniversite) {
        Universite universite = charger(idUniversite);
        UniversiteResponse reponse = UniversiteResponse.of(universite);
        if (universite.getIdFoyer() == null) {
            return new UniversiteDetails(reponse, null, "Aucun foyer affecté");
        }
        try {
            return new UniversiteDetails(reponse, foyers.foyer(universite.getIdFoyer()), "OK");
        } catch (ServiceIndisponibleException indisponible) {
            return new UniversiteDetails(reponse, null,
                    "foyer-service indisponible : informations du foyer momentanément absentes (repli)");
        }
    }

    public UniversiteResponse creer(UniversiteRequest requete) {
        if (universites.existsByNomUniversite(requete.nomUniversite())) {
            throw new ConflitException("L'université « " + requete.nomUniversite() + " » existe déjà");
        }
        return UniversiteResponse.of(universites.save(new Universite(requete.nomUniversite(), requete.adresse())));
    }

    public UniversiteResponse modifier(Long idUniversite, UniversiteRequest requete) {
        Universite universite = charger(idUniversite);
        if (universites.existsByNomUniversiteAndIdUniversiteNot(requete.nomUniversite(), idUniversite)) {
            throw new ConflitException("L'université « " + requete.nomUniversite() + " » existe déjà");
        }
        universite.setNomUniversite(requete.nomUniversite());
        universite.setAdresse(requete.adresse());
        return UniversiteResponse.of(universite);
    }

    public void supprimer(Long idUniversite) {
        universites.delete(charger(idUniversite));
    }

    /** Affecte un foyer existant (vérifié dans foyer-service) ; un foyer n'appartient qu'à une seule université. */
    public UniversiteResponse affecterFoyer(Long idUniversite, Long idFoyer) {
        Universite universite = charger(idUniversite);
        FoyerDto foyer = foyers.foyer(idFoyer); // appel résilient : 404 si le foyer n'existe pas, 503 si panne
        universites.findByIdFoyer(foyer.idFoyer())
                .filter(autre -> !autre.getIdUniversite().equals(idUniversite))
                .ifPresent(autre -> {
                    throw new ConflitException("Le foyer « " + foyer.nomFoyer() + " » est déjà affecté à "
                            + autre.getNomUniversite());
                });
        universite.setIdFoyer(foyer.idFoyer());
        return UniversiteResponse.of(universite);
    }

    public UniversiteResponse desaffecterFoyer(Long idUniversite) {
        Universite universite = charger(idUniversite);
        universite.setIdFoyer(null);
        return UniversiteResponse.of(universite);
    }

    private Universite charger(Long idUniversite) {
        return universites.findById(idUniversite)
                .orElseThrow(() -> new RessourceIntrouvableException("Aucune université avec l'id " + idUniversite));
    }
}
