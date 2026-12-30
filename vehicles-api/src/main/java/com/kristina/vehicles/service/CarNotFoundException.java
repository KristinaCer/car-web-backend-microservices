package com.kristina.vehicles.service;

public class CarNotFoundException extends RuntimeException {

    public CarNotFoundException() {
        super("Car not found");
    }
}
