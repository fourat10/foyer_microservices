package tn.fst.foyer.chambre.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.UnknownHostException;

/** Identité de cette instance (nom@machine:port), renvoyée avec chaque chambre pour voir l'équilibrage de charge. */
@Component
public class InstanceInfo {

    private final String instance;

    public InstanceInfo(@Value("${spring.application.name}") String application, @Value("${server.port}") int port) {
        this.instance = application + "@" + machine() + ":" + port;
    }

    public String instance() {
        return instance;
    }

    private static String machine() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "inconnue";
        }
    }
}
