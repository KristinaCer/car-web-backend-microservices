package com.kristina.vehicles.service;

public class UnknownManufacturerException extends RuntimeException {

    public UnknownManufacturerException() {
        super("Unknown manufacturer code");
    }
}
