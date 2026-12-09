package tn.fst.foyer.reservation.query;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import tn.fst.foyer.reservation.coreapi.ReservationDto;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Vue de lecture (côté requête), dans MySQL. Elle n'est écrite que par ReservationProjection,
 * à partir des événements : on peut la supprimer et la reconstruire en rejouant les événements.
 */
@Entity
@Table(name = "reservation_vue")
public class ReservationVue {

    @Id
    private String reservationId;

    @Column(nullable = false)
    private Long idChambre;

    private int anneeUniversitaire;

    private int capacite;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "reservation_vue_etudiants", joinColumns = @JoinColumn(name = "reservation_id"))
    @Column(name = "cin_etudiant", length = 8)
    private Set<String> etudiants = new HashSet<>();

    private Instant derniereMiseAJour;

    protected ReservationVue() {
        // pour JPA
    }

    public ReservationVue(String reservationId, Long idChambre, int anneeUniversitaire, int capacite, Instant creation) {
        this.reservationId = reservationId;
        this.idChambre = idChambre;
        this.anneeUniversitaire = anneeUniversitaire;
        this.capacite = capacite;
        this.derniereMiseAJour = creation;
    }

    public void ajouter(String cinEtudiant, Instant date) {
        etudiants.add(cinEtudiant);
        derniereMiseAJour = date;
    }

    public void retirer(String cinEtudiant, Instant date) {
        etudiants.remove(cinEtudiant);
        derniereMiseAJour = date;
    }

    public ReservationDto toDto() {
        List<String> liste = etudiants.stream().sorted().toList();
        return new ReservationDto(reservationId, idChambre, anneeUniversitaire, capacite, liste,
                Math.max(0, capacite - liste.size()), liste.size() >= capacite, String.valueOf(derniereMiseAJour));
    }

    public String getReservationId() {
        return reservationId;
    }
}
