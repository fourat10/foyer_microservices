package tn.fst.foyer.reservation.client;

/** Étudiant lu dans etudiant-service ; source = "etudiant-service" ou le cache local de la méthode de repli. */
public record EtudiantDto(Long idEtudiant, String nomEtudiant, String prenomEtudiant, String cin, String ecole,
                          String source) {

    public EtudiantDto avecSource(String nouvelleSource) {
        return new EtudiantDto(idEtudiant, nomEtudiant, prenomEtudiant, cin, ecole, nouvelleSource);
    }
}
