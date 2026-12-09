package tn.fst.foyer.etudiant.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.foyer.etudiant.entity.Etudiant;

import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    Optional<Etudiant> findByCin(String cin);

    boolean existsByCin(String cin);

    boolean existsByCinAndIdEtudiantNot(String cin, Long idEtudiant);
}
