package edu.campus.rooms.availability;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import edu.campus.rooms.reservation.TimeSlot;

/** Subtracts occupied slots from an opening window. */
final class FreeSlots {

    private FreeSlots() {
    }

    static List<TimeSlot> between(LocalDateTime from, LocalDateTime to, List<TimeSlot> occupied) {
        List<TimeSlot> free = new ArrayList<>();
        LocalDateTime cursor = from;
        for (TimeSlot busy : occupied.stream().sorted(Comparator.comparing(TimeSlot::start)).toList()) {
            LocalDateTime gapEnd = busy.start().isBefore(to) ? busy.start() : to;
            if (gapEnd.isAfter(cursor)) {
                free.add(new TimeSlot(cursor, gapEnd));
            }
            if (busy.end().isAfter(cursor)) {
                cursor = busy.end();
            }
        }
        if (cursor.isBefore(to)) {
            free.add(new TimeSlot(cursor, to));
        }
        return free;
    }
}
