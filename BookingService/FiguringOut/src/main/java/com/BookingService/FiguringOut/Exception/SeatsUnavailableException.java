package com.BookingService.FiguringOut.Exception;

import java.util.UUID;

import com.BookingService.FiguringOut.model.ReservationResponse;

@ExceptionHandler
public class SeatsUnavailableException extends RuntimeException {

    public SeatsUnavailableException(UUID eventId) {
        super("Seats are unavailable for the requested event.");
    }

}
