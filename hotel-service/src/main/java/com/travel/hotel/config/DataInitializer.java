package com.travel.hotel.config;

import com.travel.hotel.entity.Hotel;
import com.travel.hotel.repository.HotelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final HotelRepository hotelRepository;

    @Override
    public void run(String... args) {
        hotelRepository.save(new Hotel(55L, "Grand Plaza Hotel", "London", 150.0, 20));
        hotelRepository.save(new Hotel(56L, "Ocean View Resort", "Miami", 200.0, 15));
        hotelRepository.save(new Hotel(57L, "Mountain Lodge", "Denver", 120.0, 0));
    }
}
