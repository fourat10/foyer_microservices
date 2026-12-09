package tn.fst.foyer.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ConfigServerApplicationTests {

    @Autowired
    TestRestTemplate rest;

    @Test
    void servesTheResilienceConfigurationOfReservationService() {
        String configuration = rest.getForObject("/reservation-service/default", String.class);

        assertThat(configuration)
                .contains("resilience4j.retry.configs.default.max-attempts")
                .contains("resilience4j.retry.instances.chambreService.base-config")
                .contains("resilience4j.circuitbreaker.configs.default.failure-rate-threshold")
                .contains("resilience4j.ratelimiter.instances.reservationApi.limit-for-period");
    }

    @Test
    void servesTheSharedConfigurationToEveryService() {
        String configuration = rest.getForObject("/foyer-service/default", String.class);

        assertThat(configuration)
                .contains("eureka.client.service-url.defaultZone")
                .contains("management.tracing.sampling.probability");
    }
}
