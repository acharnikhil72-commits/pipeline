package com.BookingService.FiguringOut.Service;

import java.util.List;
import java.util.UUID;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.BookingService.FiguringOut.EventServiceClient;
import com.BookingService.FiguringOut.model.ReservationResponse;

@Service
public class BookingServuce {
    public EventServiceClient eventServiceClient;

    public BookingServuce(EventServiceClient eventServiceClient) {
        this.eventServiceClient = eventServiceClient;

    }

    @Cacheable(value = "reservationCache", key = "#Booking") // need to add TTL as 10 mins
    public ReservationResponse getBookingResponse(UUID eventId, List<String> requestedSeats) {
        ReservationResponse reservationResponse = eventServiceClient.ReserveEvent(eventId, requestedSeats);
        return reservationResponse;

        // check if the vent id and the seats in cache if yes return cant book this seat
        // else go further

    }

}
