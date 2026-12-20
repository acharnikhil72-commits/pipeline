package com.BookingService.FiguringOut;

import java.util.List;
import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import org.springframework.web.bind.annotation.RequestParam;

import com.BookingService.FiguringOut.model.ReservationResponse;

@FeignClient(name = "inventory-service", url = "http://localhost:8081/eventServiceFeignClient")
public interface EventServiceClient {

    @PutMapping("/{id}")
    public ReservationResponse ReserveEvent(@PathVariable UUID id, @RequestParam List<String> requestedSeats);

}
