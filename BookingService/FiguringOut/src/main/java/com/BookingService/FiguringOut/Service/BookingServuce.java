package com.BookingService.FiguringOut.Service;

import java.util.List;
import java.util.UUID;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.BookingService.FiguringOut.EventServiceClient;
import com.BookingService.FiguringOut.Exception.SeatsUnavailableException;
import com.BookingService.FiguringOut.model.ReservationResponse;

@Service
public class BookingServuce {
    public EventServiceClient eventServiceClient;

    public CacheManager cacheManager;

    public BookingServuce(EventServiceClient eventServiceClient, CacheManager cacheManager) {
        this.eventServiceClient = eventServiceClient;
        this.cacheManager = cacheManager;
    }

    @Cacheable(value = "reservationCache", key = "#eventId + ':' + #requestedSeats") // need to add TTL as 10 mins
    public ReservationResponse getBookingResponse(UUID eventId, List<String> requestedSeats) {

        Cache cache = cacheManager.getCache("reservationCache");
        if (cache != null && cache.get(eventId.toString()) != null) {
            // If the event ID is already in the cache, return a response indicating that
            // the seats are unavailable
            throw new SeatsUnavailableException(eventId);

        }
        


        // it returns the seats available for the requested event and reserves them if they are available
        //if it is not in cache
        ReservationResponse reservationResponse = eventServiceClient.ReserveEvent(eventId, requestedSeats);
        return reservationResponse;

    }

}
