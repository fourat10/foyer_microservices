package tn.fst.foyer.chambre.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import tn.fst.foyer.chambre.entity.Chambre;
import tn.fst.foyer.chambre.entity.TypeChambre;

public final class ChambreDtos {

    private ChambreDtos() {
    }

    public record ChambreRequest(@NotNull @Positive Long numeroChambre, @NotNull TypeChambre typeChambre,
                                 @NotNull Long idBloc) {
    }

    /**
     * @param instance instance de chambre-service qui a répondu (nom@machine:port) : montre l'équilibrage de charge
     */
    public record ChambreResponse(Long idChambre, Long numeroChambre, TypeChambre typeChambre, int capacite,
                                  Long idBloc, String instance) {

        public static ChambreResponse of(Chambre chambre, String instance) {
            return new ChambreResponse(chambre.getIdChambre(), chambre.getNumeroChambre(), chambre.getTypeChambre(),
                    chambre.getTypeChambre().capacite(), chambre.getIdBloc(), instance);
        }
    }
}
