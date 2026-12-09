package tn.fst.foyer.chambre.entity;

/** Le type d'une chambre fixe son nombre de places. */
public enum TypeChambre {
    SIMPLE(1),
    DOUBLE(2),
    TRIPLE(3);

    private final int capacite;

    TypeChambre(int capacite) {
        this.capacite = capacite;
    }

    public int capacite() {
        return capacite;
    }
}
