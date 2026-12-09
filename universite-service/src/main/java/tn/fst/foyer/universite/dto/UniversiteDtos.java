package tn.fst.foyer.universite.dto;

import jakarta.validation.constraints.NotBlank;
import tn.fst.foyer.universite.client.FoyerDto;
import tn.fst.foyer.universite.entity.Universite;

public final class UniversiteDtos {

    private UniversiteDtos() {
    }

    public record UniversiteRequest(@NotBlank String nomUniversite, String adresse) {
    }

    public record UniversiteResponse(Long idUniversite, String nomUniversite, String adresse, Long idFoyer) {

        public static UniversiteResponse of(Universite universite) {
            return new UniversiteResponse(universite.getIdUniversite(), universite.getNomUniversite(),
                    universite.getAdresse(), universite.getIdFoyer());
        }
    }

    /**
     * Université et son foyer (lu dans foyer-service).
     * Si foyer-service ne répond pas, foyer est null et foyerStatut l'explique : mode dégradé.
     */
    public record UniversiteDetails(UniversiteResponse universite, FoyerDto foyer, String foyerStatut) {
    }
}
