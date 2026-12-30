package com.kristina.boogle.maps;

/**
 * An address, split into street, city, state and zip code.
 */
public record Address(String address, String city, String state, String zip) {
}
