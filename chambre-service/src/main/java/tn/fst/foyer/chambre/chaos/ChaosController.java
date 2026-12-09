package tn.fst.foyer.chambre.chaos;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Pilotage des pannes simulées, directement sur le port de l'instance (pas via la passerelle) :
 * PUT http://localhost:8093/api/chaos?latenceMs=7000 ne ralentit que l'instance 8093.
 */
@RestController
@RequestMapping("/api/chaos")
@ConditionalOnProperty(prefix = "chaos", name = "enabled", havingValue = "true")
@Tag(name = "Chaos (démonstration des pannes)")
public class ChaosController {

    private final Chaos chaos;

    public ChaosController(Chaos chaos) {
        this.chaos = chaos;
    }

    @GetMapping
    public Chaos.Etat etat() {
        return chaos.etat();
    }

    @PutMapping
    @Operation(summary = "Activer des pannes sur cette instance")
    public Chaos.Etat configurer(@RequestParam(defaultValue = "0") long latenceMs,
                                 @RequestParam(defaultValue = "false") boolean reponsesCorrompues,
                                 @RequestParam(defaultValue = "false") boolean erreurServeur) {
        return chaos.configurer(latenceMs, reponsesCorrompues, erreurServeur);
    }

    @DeleteMapping
    @Operation(summary = "Revenir à un fonctionnement normal")
    public Chaos.Etat reinitialiser() {
        return chaos.configurer(0, false, false);
    }
}
