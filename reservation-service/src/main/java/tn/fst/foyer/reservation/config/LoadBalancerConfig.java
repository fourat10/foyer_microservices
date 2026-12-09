package tn.fst.foyer.reservation.config;

import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClients;
import org.springframework.context.annotation.Configuration;

/** Tous les services appelés par Feign (chambre-service, etudiant-service) utilisent la liste d'instances triée. */
@Configuration
@LoadBalancerClients(defaultConfiguration = InstancesTrieesConfiguration.class)
public class LoadBalancerConfig {
}
