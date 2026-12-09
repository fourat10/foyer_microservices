package tn.fst.foyer.chambre.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.foyer.chambre.client.BlocDto;
import tn.fst.foyer.chambre.client.BlocRemoteService;
import tn.fst.foyer.chambre.dto.ChambreDtos.ChambreRequest;
import tn.fst.foyer.chambre.dto.ChambreDtos.ChambreResponse;
import tn.fst.foyer.chambre.entity.Chambre;
import tn.fst.foyer.chambre.entity.TypeChambre;
import tn.fst.foyer.chambre.exception.ConflitException;
import tn.fst.foyer.chambre.exception.RessourceIntrouvableException;
import tn.fst.foyer.chambre.repository.ChambreRepository;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class ChambreService {

    private final ChambreRepository chambres;
    private final BlocRemoteService blocs;
    private final InstanceInfo instance;

    public ChambreService(ChambreRepository chambres, BlocRemoteService blocs, InstanceInfo instance) {
        this.chambres = chambres;
        this.blocs = blocs;
        this.instance = instance;
    }

    @Transactional(readOnly = true)
    public List<ChambreResponse> lister(Long idBloc, TypeChambre type) {
        List<Chambre> resultat;
        if (idBloc != null && type != null) {
            resultat = chambres.findByIdBlocAndTypeChambre(idBloc, type);
        } else if (idBloc != null) {
            resultat = chambres.findByIdBloc(idBloc);
        } else if (type != null) {
            resultat = chambres.findByTypeChambre(type);
        } else {
            resultat = chambres.findAll();
        }
        return resultat.stream().map(this::reponse).toList();
    }

    @Transactional(readOnly = true)
    public ChambreResponse trouver(Long idChambre) {
        return reponse(charger(idChambre));
    }

    public ChambreResponse creer(ChambreRequest requete) {
        if (chambres.existsByNumeroChambre(requete.numeroChambre())) {
            throw new ConflitException("La chambre n° " + requete.numeroChambre() + " existe déjà");
        }
        BlocDto bloc = blocs.bloc(requete.idBloc()); // appel résilient vers foyer-service
        verifierCapaciteDuBloc(bloc, requete.typeChambre().capacite(), null);
        return reponse(chambres.save(new Chambre(requete.numeroChambre(), requete.typeChambre(), bloc.idBloc())));
    }

    public ChambreResponse modifier(Long idChambre, ChambreRequest requete) {
        Chambre chambre = charger(idChambre);
        if (chambres.existsByNumeroChambreAndIdChambreNot(requete.numeroChambre(), idChambre)) {
            throw new ConflitException("La chambre n° " + requete.numeroChambre() + " existe déjà");
        }
        BlocDto bloc = blocs.bloc(requete.idBloc());
        verifierCapaciteDuBloc(bloc, requete.typeChambre().capacite(), idChambre);
        chambre.setNumeroChambre(requete.numeroChambre());
        chambre.setTypeChambre(requete.typeChambre());
        chambre.setIdBloc(bloc.idBloc());
        return reponse(chambre);
    }

    public void supprimer(Long idChambre) {
        chambres.delete(charger(idChambre));
    }

    /** Règle métier : les places des chambres d'un bloc ne dépassent jamais la capacité du bloc. */
    private void verifierCapaciteDuBloc(BlocDto bloc, int placesDeLaChambre, Long idChambreModifiee) {
        int placesDejaPrises = chambres.findByIdBloc(bloc.idBloc()).stream()
                .filter(autre -> !Objects.equals(autre.getIdChambre(), idChambreModifiee))
                .mapToInt(autre -> autre.getTypeChambre().capacite())
                .sum();
        if (placesDejaPrises + placesDeLaChambre > bloc.capaciteBloc()) {
            throw new ConflitException("Capacité du bloc « " + bloc.nomBloc() + " » dépassée : "
                    + (placesDejaPrises + placesDeLaChambre) + " places pour " + bloc.capaciteBloc());
        }
    }

    private Chambre charger(Long idChambre) {
        return chambres.findById(idChambre)
                .orElseThrow(() -> new RessourceIntrouvableException("Aucune chambre avec l'id " + idChambre));
    }

    private ChambreResponse reponse(Chambre chambre) {
        return ChambreResponse.of(chambre, instance.instance());
    }
}
