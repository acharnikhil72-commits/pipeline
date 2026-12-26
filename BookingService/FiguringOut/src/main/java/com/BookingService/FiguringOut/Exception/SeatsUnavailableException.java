package com.BookingService.FiguringOut.Exception;

import java.util.UUID;

public class SeatsUnavailableException extends RuntimeException {

    public SeatsUnavailableException(UUID eventId) {
        super("Seats are unavailable for the requested event.");
    }

}
