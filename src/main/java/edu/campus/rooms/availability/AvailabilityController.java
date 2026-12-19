package edu.campus.rooms.availability;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import edu.campus.rooms.reservation.TimeSlot;

@RestController
class AvailabilityController {

    private final AvailabilityService availability;

    AvailabilityController(AvailabilityService availability) {
        this.availability = availability;
    }

    record AvailabilityView(Long roomId, LocalDate date, List<TimeSlot> free) {
    }

    @GetMapping("/api/rooms/{id}/availability")
    AvailabilityView availability(@PathVariable Long id, @RequestParam LocalDate date) {
        return new AvailabilityView(id, date, availability.freeSlots(id, date));
    }
}
