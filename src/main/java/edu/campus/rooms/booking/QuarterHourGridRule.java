package edu.campus.rooms.booking;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Component;

import edu.campus.rooms.reservation.TimeSlot;
import edu.campus.rooms.room.Room;
import edu.campus.rooms.shared.BusinessRuleException;

/** Reservations start and end at :00, :15, :30 or :45. */
@Component
class QuarterHourGridRule implements BookingRule {

    private static final int GRID_MINUTES = 15;

    @Override
    public void check(Room room, String username, TimeSlot slot) {
        if (!isOnGrid(slot.start()) || !isOnGrid(slot.end())) {
            throw BusinessRuleException.invalid("NOT_ON_GRID",
                    "A reservation must start and end at :00, :15, :30 or :45.");
        }
    }

    private static boolean isOnGrid(LocalDateTime time) {
        return time.getMinute() % GRID_MINUTES == 0 && time.equals(time.truncatedTo(ChronoUnit.MINUTES));
    }
}
