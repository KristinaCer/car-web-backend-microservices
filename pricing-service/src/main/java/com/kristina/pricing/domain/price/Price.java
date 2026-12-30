package com.kristina.pricing.domain.price;

import java.math.BigDecimal;

/**
 * Represents the price of a given vehicle, including currency.
 */
public record Price(String currency, BigDecimal price, Long vehicleId) {
}
