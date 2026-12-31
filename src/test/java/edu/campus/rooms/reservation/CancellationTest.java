package edu.campus.rooms.reservation;

import static edu.campus.rooms.shared.FixedClockConfig.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.rooms.shared.FixedClockConfig;

@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfig.class)
@Transactional
class CancellationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ReservationRepository reservations;

    private Reservation reservationOfStudent1(LocalDateTime start) {
        return reservations.saveAndFlush(
                Reservation.confirmed(1L, "student1", start, start.plusHours(1), NOW.minusDays(1)));
    }

    private ResultActions cancel(Long id, String username, String role) throws Exception {
        return mvc.perform(post("/api/reservations/{id}/cancel", id).with(user(username).roles(role)).with(csrf()));
    }

    @Test
    void theOwnerCanCancel() throws Exception {
        Reservation reservation = reservationOfStudent1(NOW.plusDays(1));

        cancel(reservation.getId(), "student1", "STUDENT")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        assertThat(reservation.getCancelledBy()).isEqualTo("student1");
    }

    @Test
    void anotherStudentCannotCancel() throws Exception {
        Reservation reservation = reservationOfStudent1(NOW.plusDays(1));

        cancel(reservation.getId(), "student2", "STUDENT")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("NOT_YOUR_RESERVATION"));

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void anAdministratorCanCancelForAStudent() throws Exception {
        Reservation reservation = reservationOfStudent1(NOW.plusDays(1));

        cancel(reservation.getId(), "admin", "ADMIN").andExpect(status().isOk());

        assertThat(reservation.getCancelledBy()).isEqualTo("admin");
    }

    @Test
    void anAdministratorCanCancelUntilExactlyTheStart() throws Exception {
        cancel(reservationOfStudent1(NOW.plusMinutes(1)).getId(), "admin", "ADMIN").andExpect(status().isOk());
        cancel(reservationOfStudent1(NOW).getId(), "admin", "ADMIN")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_STARTED"));
    }

    @Test
    void onlyAnAdministratorCanCancelFromThirtyMinutesBeforeTheStart() throws Exception {
        cancel(reservationOfStudent1(NOW.plusMinutes(31)).getId(), "student1", "STUDENT").andExpect(status().isOk());

        Reservation late = reservationOfStudent1(NOW.plusMinutes(30));
        cancel(late.getId(), "student1", "STUDENT")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("TOO_LATE_TO_CANCEL"));
        assertThat(late.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);

        cancel(late.getId(), "admin", "ADMIN").andExpect(status().isOk());
    }

    @Test
    void anUnknownReservationIsReported() throws Exception {
        cancel(999L, "student1", "STUDENT").andExpect(status().isNotFound());
    }

    @Test
    void studentsSeeOnlyTheirOwnReservations() throws Exception {
        reservationOfStudent1(NOW.plusDays(1));

        mvc.perform(get("/api/reservations/mine").with(user("student1")))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].username").value("student1"));
        mvc.perform(get("/api/reservations/mine").with(user("student2")))
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
