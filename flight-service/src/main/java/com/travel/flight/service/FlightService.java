package com.travel.flight.service;

import com.travel.flight.dto.FlightResponse;
import com.travel.flight.entity.Flight;
import com.travel.flight.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FlightService {
    private final FlightRepository flightRepository;

    public FlightResponse getFlightById(Long id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + id));
        
        return new FlightResponse(
                flight.getId(),
                flight.getFlightNumber(),
                flight.getOrigin(),
                flight.getDestination(),
                flight.getPrice(),
                flight.getAvailableSeats(),
                flight.getAvailableSeats() > 0
        );
    }
}
