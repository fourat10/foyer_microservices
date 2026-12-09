package tn.fst.foyer.etudiant.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.foyer.etudiant.dto.EtudiantDtos.EtudiantRequest;
import tn.fst.foyer.etudiant.dto.EtudiantDtos.EtudiantResponse;
import tn.fst.foyer.etudiant.entity.Etudiant;
import tn.fst.foyer.etudiant.exception.ConflitException;
import tn.fst.foyer.etudiant.exception.RessourceIntrouvableException;
import tn.fst.foyer.etudiant.repository.EtudiantRepository;

import java.util.List;

@Service
@Transactional
public class EtudiantService {

    private final EtudiantRepository etudiants;

    public EtudiantService(EtudiantRepository etudiants) {
        this.etudiants = etudiants;
    }

    @Transactional(readOnly = true)
    public List<EtudiantResponse> lister() {
        return etudiants.findAll().stream().map(EtudiantResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public EtudiantResponse trouver(Long idEtudiant) {
        return EtudiantResponse.of(charger(idEtudiant));
    }

    @Transactional(readOnly = true)
    public EtudiantResponse trouverParCin(String cin) {
        return etudiants.findByCin(cin).map(EtudiantResponse::of)
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun étudiant avec le CIN " + cin));
    }

    public EtudiantResponse creer(EtudiantRequest requete) {
        if (etudiants.existsByCin(requete.cin())) {
            throw new ConflitException("Un étudiant avec le CIN " + requete.cin() + " existe déjà");
        }
        Etudiant etudiant = new Etudiant(requete.nomEtudiant(), requete.prenomEtudiant(), requete.cin(),
                requete.ecole(), requete.dateNaissance());
        return EtudiantResponse.of(etudiants.save(etudiant));
    }

    public EtudiantResponse modifier(Long idEtudiant, EtudiantRequest requete) {
        Etudiant etudiant = charger(idEtudiant);
        if (etudiants.existsByCinAndIdEtudiantNot(requete.cin(), idEtudiant)) {
            throw new ConflitException("Un autre étudiant a déjà le CIN " + requete.cin());
        }
        etudiant.setNomEtudiant(requete.nomEtudiant());
        etudiant.setPrenomEtudiant(requete.prenomEtudiant());
        etudiant.setCin(requete.cin());
        etudiant.setEcole(requete.ecole());
        etudiant.setDateNaissance(requete.dateNaissance());
        return EtudiantResponse.of(etudiant);
    }

    public void supprimer(Long idEtudiant) {
        etudiants.delete(charger(idEtudiant));
    }

    private Etudiant charger(Long idEtudiant) {
        return etudiants.findById(idEtudiant)
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun étudiant avec l'id " + idEtudiant));
    }
}
