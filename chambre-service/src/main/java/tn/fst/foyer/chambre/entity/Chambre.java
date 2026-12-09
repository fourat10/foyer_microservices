package tn.fst.foyer.chambre.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Chambre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idChambre;

    @Column(nullable = false, unique = true)
    private Long numeroChambre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeChambre typeChambre;

    /** Bloc géré par foyer-service : seul son identifiant est stocké ici (une base par microservice). */
    @Column(nullable = false)
    private Long idBloc;

    protected Chambre() {
        // pour JPA
    }

    public Chambre(Long numeroChambre, TypeChambre typeChambre, Long idBloc) {
        this.numeroChambre = numeroChambre;
        this.typeChambre = typeChambre;
        this.idBloc = idBloc;
    }

    public Long getIdChambre() {
        return idChambre;
    }

    public Long getNumeroChambre() {
        return numeroChambre;
    }

    public void setNumeroChambre(Long numeroChambre) {
        this.numeroChambre = numeroChambre;
    }

    public TypeChambre getTypeChambre() {
        return typeChambre;
    }

    public void setTypeChambre(TypeChambre typeChambre) {
        this.typeChambre = typeChambre;
    }

    public Long getIdBloc() {
        return idBloc;
    }

    public void setIdBloc(Long idBloc) {
        this.idBloc = idBloc;
    }
}
