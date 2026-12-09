package tn.fst.foyer.foyers.web;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.foyer.foyers.dto.FoyerDtos.BlocRequest;
import tn.fst.foyer.foyers.dto.FoyerDtos.BlocResponse;
import tn.fst.foyer.foyers.service.BlocService;

import java.util.List;

@RestController
@RequestMapping("/api/blocs")
@Tag(name = "Blocs")
public class BlocController {

    private final BlocService blocService;

    public BlocController(BlocService blocService) {
        this.blocService = blocService;
    }

    @GetMapping
    public List<BlocResponse> lister() {
        return blocService.lister();
    }

    /** Utilisé par chambre-service (Feign) pour vérifier un bloc et sa capacité. */
    @GetMapping("/{idBloc}")
    public BlocResponse trouver(@PathVariable Long idBloc) {
        return blocService.trouver(idBloc);
    }

    @PutMapping("/{idBloc}")
    public BlocResponse modifier(@PathVariable Long idBloc, @Valid @RequestBody BlocRequest requete) {
        return blocService.modifier(idBloc, requete);
    }

    @DeleteMapping("/{idBloc}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long idBloc) {
        blocService.supprimer(idBloc);
    }
}
