package tn.fst.foyer.etudiant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import tn.fst.foyer.etudiant.entity.Etudiant;

import java.time.LocalDate;

public final class EtudiantDtos {

    private EtudiantDtos() {
    }

    public record EtudiantRequest(
            @NotBlank String nomEtudiant,
            @NotBlank String prenomEtudiant,
            @NotBlank @Pattern(regexp = "\\d{8}", message = "le CIN contient exactement 8 chiffres") String cin,
            String ecole,
            @NotNull @Past LocalDate dateNaissance) {
    }

    public record EtudiantResponse(Long idEtudiant, String nomEtudiant, String prenomEtudiant, String cin,
                                   String ecole, LocalDate dateNaissance) {

        public static EtudiantResponse of(Etudiant etudiant) {
            return new EtudiantResponse(etudiant.getIdEtudiant(), etudiant.getNomEtudiant(),
                    etudiant.getPrenomEtudiant(), etudiant.getCin(), etudiant.getEcole(), etudiant.getDateNaissance());
        }
    }
}
