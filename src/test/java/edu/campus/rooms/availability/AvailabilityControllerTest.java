package edu.campus.rooms.availability;

import static edu.campus.rooms.shared.FixedClockConfig.NOW;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.rooms.reservation.Reservation;
import edu.campus.rooms.reservation.ReservationRepository;
import edu.campus.rooms.shared.FixedClockConfig;

/** "Now" is Monday 1 March 2027, 09:00. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfig.class)
@Transactional
@WithMockUser("student1")
class AvailabilityControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ReservationRepository reservations;

    private ResultActions availability(long room, String date) throws Exception {
        return mvc.perform(get("/api/rooms/{id}/availability", room).param("date", date));
    }

    @Test
    void showsTheGapsAroundAReservation() throws Exception {
        var start = NOW.plusDays(1).withHour(10);
        reservations.saveAndFlush(Reservation.confirmed(1L, "student2", start, start.plusHours(1), NOW));

        availability(1, "2027-03-02")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.free", hasSize(2)))
                .andExpect(jsonPath("$.free[0].start").value("2027-03-02T08:00:00"))
                .andExpect(jsonPath("$.free[0].end").value("2027-03-02T10:00:00"))
                .andExpect(jsonPath("$.free[1].start").value("2027-03-02T11:00:00"));
    }

    @Test
    void offersOnlyTheRestOfToday() throws Exception {
        availability(1, "2027-03-01").andExpect(jsonPath("$.free[0].start").value("2027-03-01T09:00:00"));
        availability(1, "2027-02-28").andExpect(jsonPath("$.free", hasSize(0)));
    }

    @Test
    void refusesUnknownRoomsAndBadDates() throws Exception {
        availability(999, "2027-03-02").andExpect(status().isNotFound());
        availability(1, "tomorrow").andExpect(status().isBadRequest());
    }
}
