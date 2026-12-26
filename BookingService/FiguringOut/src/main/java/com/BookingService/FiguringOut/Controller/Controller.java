package com.BookingService.FiguringOut.Controller;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.BookingService.FiguringOut.Service.BookingServuce;
import com.BookingService.FiguringOut.model.ReservationResponse;

@RestController
@RequestMapping("/booking")
public class Controller {

    public BookingServuce bookingService;

    public Controller(BookingServuce bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public ReservationResponse getBookingResponse(@RequestParam UUID eventId,
            @RequestParam List<String> requestedSeats) {
        return bookingService.getBookingResponse(eventId, requestedSeats);
    }

}
