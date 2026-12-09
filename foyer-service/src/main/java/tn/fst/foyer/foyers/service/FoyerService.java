package tn.fst.foyer.foyers.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.foyer.foyers.dto.FoyerDtos.FoyerRequest;
import tn.fst.foyer.foyers.dto.FoyerDtos.FoyerResponse;
import tn.fst.foyer.foyers.entity.Foyer;
import tn.fst.foyer.foyers.exception.ConflitException;
import tn.fst.foyer.foyers.exception.RessourceIntrouvableException;
import tn.fst.foyer.foyers.repository.FoyerRepository;

import java.util.List;

@Service
@Transactional
public class FoyerService {

    private final FoyerRepository foyers;

    public FoyerService(FoyerRepository foyers) {
        this.foyers = foyers;
    }

    @Transactional(readOnly = true)
    public List<FoyerResponse> lister() {
        return foyers.findAll().stream().map(FoyerResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public FoyerResponse trouver(Long idFoyer) {
        return FoyerResponse.of(charger(idFoyer));
    }

    public FoyerResponse creer(FoyerRequest requete) {
        if (foyers.existsByNomFoyer(requete.nomFoyer())) {
            throw new ConflitException("Un foyer nommé « " + requete.nomFoyer() + " » existe déjà");
        }
        return FoyerResponse.of(foyers.save(new Foyer(requete.nomFoyer(), requete.capaciteFoyer())));
    }

    public FoyerResponse modifier(Long idFoyer, FoyerRequest requete) {
        Foyer foyer = charger(idFoyer);
        if (foyers.existsByNomFoyerAndIdFoyerNot(requete.nomFoyer(), idFoyer)) {
            throw new ConflitException("Un foyer nommé « " + requete.nomFoyer() + " » existe déjà");
        }
        if (requete.capaciteFoyer() < foyer.capaciteUtilisee()) {
            throw new ConflitException("Capacité trop faible : " + foyer.capaciteUtilisee()
                    + " places sont déjà réparties entre les blocs");
        }
        foyer.setNomFoyer(requete.nomFoyer());
        foyer.setCapaciteFoyer(requete.capaciteFoyer());
        return FoyerResponse.of(foyer);
    }

    public void supprimer(Long idFoyer) {
        foyers.delete(charger(idFoyer));
    }

    Foyer charger(Long idFoyer) {
        return foyers.findById(idFoyer)
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun foyer avec l'id " + idFoyer));
    }
}
