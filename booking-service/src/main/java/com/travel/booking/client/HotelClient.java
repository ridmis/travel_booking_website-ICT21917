package com.travel.booking.client;

import com.travel.booking.dto.HotelResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "hotel-service", url = "${hotel.service.url}")
public interface HotelClient {
    
    @GetMapping("/api/hotels/{id}")
    HotelResponse getHotelById(@PathVariable Long id);
}
