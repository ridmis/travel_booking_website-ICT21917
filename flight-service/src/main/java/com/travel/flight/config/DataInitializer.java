package com.travel.flight.config;

import com.travel.flight.entity.Flight;
import com.travel.flight.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final FlightRepository flightRepository;

    @Override
    public void run(String... args) {
        flightRepository.save(new Flight(200L, "AA100", "New York", "London", 500.0, 50));
        flightRepository.save(new Flight(201L, "BA200", "Paris", "Tokyo", 800.0, 30));
        flightRepository.save(new Flight(202L, "UA300", "Los Angeles", "Dubai", 650.0, 0));
    }
}
