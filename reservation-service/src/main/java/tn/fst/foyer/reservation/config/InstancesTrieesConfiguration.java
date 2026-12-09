package tn.fst.foyer.reservation.config;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.DelegatingServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import reactor.core.publisher.Flux;

import java.util.Comparator;
import java.util.List;

/**
 * Configuration de Spring Cloud LoadBalancer pour les appels Feign de ce service.
 *
 * Le client Eureka mélange l'ordre des instances à chaque rafraîchissement (toutes les 5 s) : le round robin,
 * qui prend "l'instance suivante" dans cette liste, peut alors renvoyer deux fois la même instance.
 * En triant la liste par adresse, deux appels successifs - et donc deux tentatives de @Retry - vont toujours
 * sur deux instances différentes : si l'une est en panne, le réessai passe par l'autre.
 *
 * Pas d'annotation @Configuration : la classe est utilisée par @LoadBalancerClients (LoadBalancerConfig),
 * dans le contexte propre à chaque service appelé.
 */
public class InstancesTrieesConfiguration {

    @Bean
    public ServiceInstanceListSupplier serviceInstanceListSupplier(ConfigurableApplicationContext context) {
        ServiceInstanceListSupplier instances = ServiceInstanceListSupplier.builder()
                .withBlockingDiscoveryClient()
                .withCaching()
                .build(context);
        return new InstancesTriees(instances);
    }

    static class InstancesTriees extends DelegatingServiceInstanceListSupplier {

        InstancesTriees(ServiceInstanceListSupplier delegate) {
            super(delegate);
        }

        @Override
        public Flux<List<ServiceInstance>> get() {
            return getDelegate().get().map(instances -> instances.stream()
                    .sorted(Comparator.comparing(ServiceInstance::getHost).thenComparingInt(ServiceInstance::getPort))
                    .toList());
        }
    }
}
