package tn.fst.foyer.reservation.client;

/**
 * Chambre lue dans chambre-service.
 *
 * @param instance instance de chambre-service qui a répondu (équilibrage de charge)
 * @param source   d'où vient la donnée : "chambre-service" ou le cache local de la méthode de repli
 */
public record ChambreDto(Long idChambre, Long numeroChambre, String typeChambre, Integer capacite, Long idBloc,
                         String instance, String source) {

    public ChambreDto avecSource(String nouvelleSource) {
        return new ChambreDto(idChambre, numeroChambre, typeChambre, capacite, idBloc, instance, nouvelleSource);
    }
}
