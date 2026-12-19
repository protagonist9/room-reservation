package edu.campus.rooms.booking;

import static edu.campus.rooms.shared.FixedClockConfig.NOW;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import edu.campus.rooms.reservation.ReservationRepository;
import edu.campus.rooms.reservation.TimeSlot;
import edu.campus.rooms.room.RoomCategory;
import edu.campus.rooms.room.RoomRepository;
import edu.campus.rooms.shared.BusinessRuleException;
import edu.campus.rooms.shared.FixedClockConfig;

/** NFR-02. Not transactional: each thread must commit for the race to be real. */
@SpringBootTest
@Import(FixedClockConfig.class)
class ConcurrentBookingTest {

    private static final int REQUESTS = 20;

    @Autowired
    BookingService bookings;

    @Autowired
    RoomRepository rooms;

    @Autowired
    ReservationRepository reservations;

    @AfterEach
    void cleanUp() {
        reservations.deleteAll();
    }

    @Test
    void onlyOneOfManySimultaneousRequestsWins() throws Exception {
        Long room = rooms.findByCategoryOrderByNameAsc(RoomCategory.STUDY_ROOM).getFirst().getId();
        TimeSlot slot = new TimeSlot(NOW.plusDays(1), NOW.plusDays(1).plusHours(1));
        CountDownLatch start = new CountDownLatch(1);

        List<String> outcomes = new ArrayList<>();
        try (var threads = Executors.newFixedThreadPool(REQUESTS)) {
            List<Future<String>> futures = new ArrayList<>();
            for (int i = 0; i < REQUESTS; i++) {
                String user = i % 2 == 0 ? "student1" : "student2";
                Callable<String> request = () -> {
                    start.await();
                    try {
                        bookings.book(room, user, slot);
                        return "BOOKED";
                    } catch (BusinessRuleException e) {
                        return e.code();
                    }
                };
                futures.add(threads.submit(request));
            }
            start.countDown();
            for (Future<String> future : futures) {
                outcomes.add(future.get());
            }
        }

        assertThat(outcomes).filteredOn("BOOKED"::equals).hasSize(1);
        assertThat(outcomes).filteredOn("SLOT_TAKEN"::equals).hasSize(REQUESTS - 1);
        assertThat(reservations.count()).isEqualTo(1);
    }
}
