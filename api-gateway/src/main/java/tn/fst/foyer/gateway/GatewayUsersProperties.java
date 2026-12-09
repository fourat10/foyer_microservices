package tn.fst.foyer.gateway;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Comptes autorisés à appeler l'API, lus dans la configuration centralisée (gateway.security.users).
 * Les mots de passe viennent de variables d'environnement ; ils sont chiffrés (bcrypt) au démarrage.
 */
@ConfigurationProperties(prefix = "gateway.security")
public record GatewayUsersProperties(List<Account> users) {

    public GatewayUsersProperties {
        users = users == null ? List.of() : List.copyOf(users);
    }

    public record Account(String username, String password, List<String> roles) {
    }
}
