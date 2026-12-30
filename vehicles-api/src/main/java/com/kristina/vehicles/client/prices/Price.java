package com.kristina.vehicles.client.prices;

import java.math.BigDecimal;

/**
 * A price as returned by the pricing service.
 */
record Price(String currency, BigDecimal price, Long vehicleId) {
}
