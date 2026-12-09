package tn.fst.foyer.universite.client;

/** Foyer tel que renvoyé par foyer-service (GET /api/foyers/{id}). */
public record FoyerDto(Long idFoyer, String nomFoyer, int capaciteFoyer, int capaciteUtilisee, int nombreBlocs) {
}
