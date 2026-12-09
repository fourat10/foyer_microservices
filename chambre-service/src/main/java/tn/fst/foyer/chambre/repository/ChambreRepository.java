package tn.fst.foyer.chambre.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.foyer.chambre.entity.Chambre;
import tn.fst.foyer.chambre.entity.TypeChambre;

import java.util.List;

public interface ChambreRepository extends JpaRepository<Chambre, Long> {

    List<Chambre> findByIdBloc(Long idBloc);

    List<Chambre> findByTypeChambre(TypeChambre typeChambre);

    List<Chambre> findByIdBlocAndTypeChambre(Long idBloc, TypeChambre typeChambre);

    boolean existsByNumeroChambre(Long numeroChambre);

    boolean existsByNumeroChambreAndIdChambreNot(Long numeroChambre, Long idChambre);
}
