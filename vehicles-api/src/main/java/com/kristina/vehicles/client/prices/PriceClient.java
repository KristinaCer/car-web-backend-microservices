package com.kristina.vehicles.client.prices;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Looks up prices in the pricing service.
 */
@Component
public class PriceClient {

    private static final Logger log = LoggerFactory.getLogger(PriceClient.class);
    private static final String NO_PRICE = "(consult price)";

    private final RestClient client;

    public PriceClient(@Qualifier("pricingRestClient") RestClient client) {
        this.client = client;
    }

    /**
     * Gets the price of a vehicle.
     *
     * @return currency and price, or a message to ask for the price if none is available
     */
    public String getPrice(Long vehicleId) {
        try {
            Price price = client.get()
                    .uri("/services/price?vehicleId={id}", vehicleId)
                    .retrieve()
                    .body(Price.class);
            return price == null ? NO_PRICE : price.currency() + " " + price.price();
        } catch (RestClientException e) {
            log.warn("Could not get a price for vehicle {}: {}", vehicleId, e.getMessage());
            return NO_PRICE;
        }
    }
}
