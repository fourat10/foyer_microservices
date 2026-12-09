package tn.fst.foyer.foyers.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.foyer.foyers.dto.FoyerDtos.BlocRequest;
import tn.fst.foyer.foyers.dto.FoyerDtos.BlocResponse;
import tn.fst.foyer.foyers.entity.Bloc;
import tn.fst.foyer.foyers.entity.Foyer;
import tn.fst.foyer.foyers.exception.ConflitException;
import tn.fst.foyer.foyers.exception.RessourceIntrouvableException;
import tn.fst.foyer.foyers.repository.BlocRepository;

import java.util.List;

@Service
@Transactional
public class BlocService {

    private final BlocRepository blocs;
    private final FoyerService foyerService;

    public BlocService(BlocRepository blocs, FoyerService foyerService) {
        this.blocs = blocs;
        this.foyerService = foyerService;
    }

    @Transactional(readOnly = true)
    public List<BlocResponse> lister() {
        return blocs.findAll().stream().map(BlocResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public List<BlocResponse> blocsDuFoyer(Long idFoyer) {
        foyerService.charger(idFoyer);
        return blocs.findByFoyerIdFoyer(idFoyer).stream().map(BlocResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public BlocResponse trouver(Long idBloc) {
        return BlocResponse.of(charger(idBloc));
    }

    public BlocResponse ajouter(Long idFoyer, BlocRequest requete) {
        Foyer foyer = foyerService.charger(idFoyer);
        if (blocs.existsByFoyerIdFoyerAndNomBloc(idFoyer, requete.nomBloc())) {
            throw new ConflitException("Le foyer a déjà un bloc nommé « " + requete.nomBloc() + " »");
        }
        verifierCapacite(foyer, requete.capaciteBloc(), 0);
        Bloc bloc = new Bloc(requete.nomBloc(), requete.capaciteBloc());
        foyer.ajouterBloc(bloc);
        return BlocResponse.of(blocs.save(bloc));
    }

    public BlocResponse modifier(Long idBloc, BlocRequest requete) {
        Bloc bloc = charger(idBloc);
        Foyer foyer = bloc.getFoyer();
        if (blocs.existsByFoyerIdFoyerAndNomBlocAndIdBlocNot(foyer.getIdFoyer(), requete.nomBloc(), idBloc)) {
            throw new ConflitException("Le foyer a déjà un bloc nommé « " + requete.nomBloc() + " »");
        }
        verifierCapacite(foyer, requete.capaciteBloc(), bloc.getCapaciteBloc());
        bloc.setNomBloc(requete.nomBloc());
        bloc.setCapaciteBloc(requete.capaciteBloc());
        return BlocResponse.of(bloc);
    }

    public void supprimer(Long idBloc) {
        Bloc bloc = charger(idBloc);
        bloc.getFoyer().getBlocs().remove(bloc);
        blocs.delete(bloc);
    }

    /** Règle métier : la somme des capacités des blocs ne dépasse jamais la capacité du foyer. */
    static void verifierCapacite(Foyer foyer, int nouvelleCapacite, int ancienneCapacite) {
        int total = foyer.capaciteUtilisee() - ancienneCapacite + nouvelleCapacite;
        if (total > foyer.getCapaciteFoyer()) {
            throw new ConflitException("Capacité du foyer dépassée : " + total + " places pour "
                    + foyer.getCapaciteFoyer() + " disponibles");
        }
    }

    private Bloc charger(Long idBloc) {
        return blocs.findById(idBloc)
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun bloc avec l'id " + idBloc));
    }
}
