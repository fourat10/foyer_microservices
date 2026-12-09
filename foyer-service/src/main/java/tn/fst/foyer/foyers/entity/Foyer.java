package tn.fst.foyer.foyers.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Foyer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idFoyer;

    @Column(nullable = false, unique = true)
    private String nomFoyer;

    private int capaciteFoyer;

    @OneToMany(mappedBy = "foyer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Bloc> blocs = new ArrayList<>();

    protected Foyer() {
        // pour JPA
    }

    public Foyer(String nomFoyer, int capaciteFoyer) {
        this.nomFoyer = nomFoyer;
        this.capaciteFoyer = capaciteFoyer;
    }

    /** Places déjà réparties entre les blocs du foyer. */
    public int capaciteUtilisee() {
        return blocs.stream().mapToInt(Bloc::getCapaciteBloc).sum();
    }

    public void ajouterBloc(Bloc bloc) {
        blocs.add(bloc);
        bloc.setFoyer(this);
    }

    public Long getIdFoyer() {
        return idFoyer;
    }

    public String getNomFoyer() {
        return nomFoyer;
    }

    public void setNomFoyer(String nomFoyer) {
        this.nomFoyer = nomFoyer;
    }

    public int getCapaciteFoyer() {
        return capaciteFoyer;
    }

    public void setCapaciteFoyer(int capaciteFoyer) {
        this.capaciteFoyer = capaciteFoyer;
    }

    public List<Bloc> getBlocs() {
        return blocs;
    }
}
