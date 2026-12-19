package edu.campus.rooms.booking;

import edu.campus.rooms.reservation.TimeSlot;
import edu.campus.rooms.room.Room;

/**
 * An extra condition for a new reservation. Every Spring bean of this type runs inside the booking
 * transaction, after the room is locked. Throw a BusinessRuleException to refuse the booking.
 */
public interface BookingRule {

    void check(Room room, String username, TimeSlot slot);
}
