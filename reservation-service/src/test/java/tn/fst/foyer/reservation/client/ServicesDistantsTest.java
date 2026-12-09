package tn.fst.foyer.reservation.client;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Défaillance "réponses incorrectes" : une réponse incohérente est rejetée comme une panne. */
class ServicesDistantsTest {

    @Test
    void aConsistentRoomIsAccepted() {
        ChambreDto chambre = new ChambreDto(5L, 101L, "DOUBLE", 2, 1L, "chambre-service@pc:8093", null);

        assertThatCode(() -> ServicesDistants.verifierChambre(chambre, 5L)).doesNotThrowAnyException();
    }

    @Test
    void aCorruptedRoomIsRejected() {
        ChambreDto corrompue = new ChambreDto(5L, 101L, null, -1, 1L, "chambre-service@pc:8093", null);

        assertThatThrownBy(() -> ServicesDistants.verifierChambre(corrompue, 5L))
                .isInstanceOf(ReponseInvalideException.class)
                .hasMessageContaining("incohérente");
    }

    @Test
    void anotherRoomThanTheOneRequestedIsRejected() {
        ChambreDto autre = new ChambreDto(6L, 102L, "SIMPLE", 1, 1L, "chambre-service@pc:8094", null);

        assertThatThrownBy(() -> ServicesDistants.verifierChambre(autre, 5L))
                .isInstanceOf(ReponseInvalideException.class);
    }

    @Test
    void aStudentWithAnotherCinIsRejected() {
        EtudiantDto etudiant = new EtudiantDto(1L, "Ben Salah", "Amira", "22222222", "FST", null);

        assertThatThrownBy(() -> ServicesDistants.verifierEtudiant(etudiant, "11111111"))
                .isInstanceOf(ReponseInvalideException.class);
    }
}
