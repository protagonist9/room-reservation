package edu.campus.rooms.booking;

import java.security.Principal;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import edu.campus.rooms.reservation.ReservationView;
import edu.campus.rooms.reservation.TimeSlot;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@RestController
class BookingController {

    private final BookingService bookings;

    BookingController(BookingService bookings) {
        this.bookings = bookings;
    }

    record BookingRequest(@NotNull Long roomId, @NotNull LocalDateTime startsAt, @NotNull LocalDateTime endsAt) {
    }

    @PostMapping("/api/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    ReservationView book(@Valid @RequestBody BookingRequest request, Principal principal) {
        TimeSlot slot = new TimeSlot(request.startsAt(), request.endsAt());
        return ReservationView.from(bookings.book(request.roomId(), principal.getName(), slot));
    }
}
