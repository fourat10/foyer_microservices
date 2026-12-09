package tn.fst.foyer.foyers.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.foyer.foyers.entity.Foyer;

public interface FoyerRepository extends JpaRepository<Foyer, Long> {

    boolean existsByNomFoyer(String nomFoyer);

    boolean existsByNomFoyerAndIdFoyerNot(String nomFoyer, Long idFoyer);
}
