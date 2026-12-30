package com.kristina.vehicles.client.maps;

import com.kristina.vehicles.domain.Location;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Looks up addresses in the maps service.
 */
@Component
public class MapsClient {

    private static final Logger log = LoggerFactory.getLogger(MapsClient.class);

    private final RestClient client;

    public MapsClient(@Qualifier("mapsRestClient") RestClient client) {
        this.client = client;
    }

    /**
     * Adds the address to a location.
     *
     * @return the same location, without an address if the maps service is unavailable
     */
    public Location getAddress(Location location) {
        try {
            Address address = client.get()
                    .uri("/maps?lat={lat}&lon={lon}", location.getLat(), location.getLon())
                    .retrieve()
                    .body(Address.class);
            if (address != null) {
                location.setAddress(address.address());
                location.setCity(address.city());
                location.setState(address.state());
                location.setZip(address.zip());
            }
        } catch (RestClientException e) {
            log.warn("Could not get an address from the maps service: {}", e.getMessage());
        }
        return location;
    }
}
