package tn.fst.foyer.chambre.client;

/** Bloc tel que renvoyé par foyer-service (GET /api/blocs/{id}). */
public record BlocDto(Long idBloc, String nomBloc, int capaciteBloc, Long idFoyer, String nomFoyer) {
}
