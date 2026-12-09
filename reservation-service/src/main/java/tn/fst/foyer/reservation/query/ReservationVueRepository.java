package tn.fst.foyer.reservation.query;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReservationVueRepository extends JpaRepository<ReservationVue, String> {

    /** Filtres facultatifs : un paramètre null n'est pas pris en compte. */
    @Query("""
            select distinct v from ReservationVue v left join v.etudiants e
            where (:cin is null or e = :cin)
              and (:annee is null or v.anneeUniversitaire = :annee)
              and (:idChambre is null or v.idChambre = :idChambre)
            order by v.reservationId
            """)
    List<ReservationVue> rechercher(@Param("cin") String cin, @Param("annee") Integer annee,
                                    @Param("idChambre") Long idChambre);
}
