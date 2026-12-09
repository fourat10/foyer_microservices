package tn.fst.foyer.foyers.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.foyer.foyers.entity.Bloc;

import java.util.List;

public interface BlocRepository extends JpaRepository<Bloc, Long> {

    List<Bloc> findByFoyerIdFoyer(Long idFoyer);

    boolean existsByFoyerIdFoyerAndNomBloc(Long idFoyer, String nomBloc);

    boolean existsByFoyerIdFoyerAndNomBlocAndIdBlocNot(Long idFoyer, String nomBloc, Long idBloc);
}
