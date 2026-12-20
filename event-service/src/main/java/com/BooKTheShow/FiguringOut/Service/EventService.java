package com.BooKTheShow.FiguringOut.Service;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.BooKTheShow.FiguringOut.DTO.ReservationResponse;
import com.BooKTheShow.FiguringOut.Exceptions.EventNotFoundException;
import com.BooKTheShow.FiguringOut.Exceptions.SeatsUnavailableException;
import com.BooKTheShow.FiguringOut.Repository.BookingRepo;
import com.BooKTheShow.FiguringOut.Repository.Event;

@Service
public class EventService {

    private final BookingRepo repository;

    public EventService(BookingRepo repository) {
        this.repository = repository;
    }

    // Create Event
    public Event createEvent(Event event) {

        event.setId(UUID.randomUUID());

        return repository.save(event);
    }

    // Get All Events
    public List<Event> getAllEvents() {

        return repository.findAll();
    }

    // Get Event By ID
    public Event getEventById(UUID id) {

        return repository.findById(id)
                .orElseThrow(() -> new EventNotFoundException(id));
    }

    // Update Event
    public Event updateEvent(UUID id, Event updatedEvent) {

        Event existingEvent = getEventById(id);

        existingEvent.setVenue(updatedEvent.getVenue());
        existingEvent.setArtistId(updatedEvent.getArtistId());
        existingEvent.setName(updatedEvent.getName());
        existingEvent.setDescription(updatedEvent.getDescription());
        existingEvent.setSeats(updatedEvent.getSeats());
        existingEvent.setLocation(updatedEvent.getLocation());
        existingEvent.setEventDate(updatedEvent.getEventDate());

        return repository.save(existingEvent);
    }

    // Delete Event
    public void deleteEvent(UUID id) {

        if (!repository.existsById(id)) {
            throw new EventNotFoundException(id);
        }

        repository.deleteById(id);
    }

    public ReservationResponse reserveEvent(UUID id, List<String> requestedSeats) {

        Event event = getEventById(id);
        ReservationResponse response = new ReservationResponse();
        HashMap<String, Boolean> seatsMap = event.getSeats();

        for (String requestedSeat : requestedSeats) {

            if (!seatsMap.containsKey(requestedSeat) ||
                    !seatsMap.get(requestedSeat)) {

                throw new SeatsUnavailableException(requestedSeats);
            }

            else if (seatsMap.containsKey(requestedSeat) && seatsMap.get(requestedSeat)) {

                response.setEventId(event.getId());
                response.setEventName(event.getName());
                response.setVenue(event.getVenue());
                response.setArtistId(event.getArtistId());
                response.setReservedSeats(requestedSeats);
                return response;
            }
        }
        for (String availableSeat : seatsMap.keySet()) {

            if (seatsMap.get(availableSeat)) {

                response.setAvailableSeats(List.of(availableSeat));
            }
        }

        return response;

    }

}
