package tn.fst.foyer.universite.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.foyer.universite.entity.Universite;

import java.util.Optional;

public interface UniversiteRepository extends JpaRepository<Universite, Long> {

    boolean existsByNomUniversite(String nomUniversite);

    boolean existsByNomUniversiteAndIdUniversiteNot(String nomUniversite, Long idUniversite);

    Optional<Universite> findByIdFoyer(Long idFoyer);
}
