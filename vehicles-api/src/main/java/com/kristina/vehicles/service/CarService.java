package com.kristina.vehicles.service;

import com.kristina.vehicles.client.maps.MapsClient;
import com.kristina.vehicles.client.prices.PriceClient;
import com.kristina.vehicles.domain.car.Car;
import com.kristina.vehicles.domain.car.CarRepository;
import com.kristina.vehicles.domain.car.Details;
import com.kristina.vehicles.domain.manufacturer.Manufacturer;
import com.kristina.vehicles.domain.manufacturer.ManufacturerRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Stores cars, and adds the price and address from the other services when one is read.
 */
@Service
public class CarService {

    private final CarRepository repository;
    private final ManufacturerRepository manufacturers;
    private final MapsClient mapsClient;
    private final PriceClient priceClient;

    public CarService(CarRepository repository, ManufacturerRepository manufacturers,
            MapsClient mapsClient, PriceClient priceClient) {
        this.repository = repository;
        this.manufacturers = manufacturers;
        this.mapsClient = mapsClient;
        this.priceClient = priceClient;
    }

    public List<Car> list() {
        return repository.findAll();
    }

    public Car findById(Long id) {
        Car car = repository.findById(id).orElseThrow(CarNotFoundException::new);
        car.setPrice(priceClient.getPrice(id));
        car.setLocation(mapsClient.getAddress(car.getLocation()));
        return car;
    }

    /**
     * Creates a car, or updates the existing one if it has an id.
     */
    @Transactional
    public Car save(Car car) {
        Car stored = car;
        if (car.getId() != null) {
            stored = repository.findById(car.getId()).orElseThrow(CarNotFoundException::new);
            stored.setLocation(car.getLocation());
            stored.setCondition(car.getCondition());
        }
        // Use the stored manufacturer, so a request cannot make up its name.
        Details details = car.getDetails();
        Manufacturer manufacturer = manufacturers.findById(details.getManufacturer().getCode())
                .orElseThrow(UnknownManufacturerException::new);
        details.setManufacturer(manufacturer);
        stored.setDetails(details);
        return repository.save(stored);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(repository.findById(id).orElseThrow(CarNotFoundException::new));
    }
}
