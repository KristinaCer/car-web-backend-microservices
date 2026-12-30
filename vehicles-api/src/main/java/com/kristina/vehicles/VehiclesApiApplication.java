package com.kristina.vehicles;

import com.kristina.vehicles.domain.manufacturer.Manufacturer;
import com.kristina.vehicles.domain.manufacturer.ManufacturerRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class VehiclesApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(VehiclesApiApplication.class, args);
    }

    /**
     * Adds the car manufacturers available to the Vehicles API.
     */
    @Bean
    CommandLineRunner initDatabase(ManufacturerRepository repository) {
        return args -> repository.saveAll(List.of(
                new Manufacturer(100, "Audi"),
                new Manufacturer(101, "Chevrolet"),
                new Manufacturer(102, "Ford"),
                new Manufacturer(103, "BMW"),
                new Manufacturer(104, "Dodge")));
    }
}
