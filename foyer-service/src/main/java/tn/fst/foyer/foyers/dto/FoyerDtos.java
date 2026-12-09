package tn.fst.foyer.foyers.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import tn.fst.foyer.foyers.entity.Bloc;
import tn.fst.foyer.foyers.entity.Foyer;

/** Données échangées par l'API : on n'expose jamais directement les entités JPA. */
public final class FoyerDtos {

    private FoyerDtos() {
    }

    public record FoyerRequest(@NotBlank String nomFoyer, @Positive int capaciteFoyer) {
    }

    public record FoyerResponse(Long idFoyer, String nomFoyer, int capaciteFoyer,
                                int capaciteUtilisee, int nombreBlocs) {

        public static FoyerResponse of(Foyer foyer) {
            return new FoyerResponse(foyer.getIdFoyer(), foyer.getNomFoyer(), foyer.getCapaciteFoyer(),
                    foyer.capaciteUtilisee(), foyer.getBlocs().size());
        }
    }

    public record BlocRequest(@NotBlank String nomBloc, @Positive int capaciteBloc) {
    }

    public record BlocResponse(Long idBloc, String nomBloc, int capaciteBloc, Long idFoyer, String nomFoyer) {

        public static BlocResponse of(Bloc bloc) {
            return new BlocResponse(bloc.getIdBloc(), bloc.getNomBloc(), bloc.getCapaciteBloc(),
                    bloc.getFoyer().getIdFoyer(), bloc.getFoyer().getNomFoyer());
        }
    }
}
