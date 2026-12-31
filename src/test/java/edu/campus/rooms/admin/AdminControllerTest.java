package edu.campus.rooms.admin;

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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.rooms.reservation.Reservation;
import edu.campus.rooms.reservation.ReservationRepository;
import edu.campus.rooms.room.RoomRepository;
import edu.campus.rooms.shared.FixedClockConfig;

@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfig.class)
@Transactional
@WithMockUser(username = "admin", roles = "ADMIN")
class AdminControllerTest {

    private static final LocalDateTime MIDNIGHT = NOW.toLocalDate().plusDays(1).atStartOfDay();

    @Autowired
    MockMvc mvc;

    @Autowired
    ReservationRepository reservations;

    @Autowired
    RoomRepository rooms;

    @BeforeEach
    void threeReservationsOnTheSameDay() {
        save(1, "student1", MIDNIGHT.plusHours(14));
        save(2, "student2", MIDNIGHT.plusHours(9));
        save(1, "student2", MIDNIGHT.plusHours(10)).cancel("student2", NOW);
        // Just outside the day on both sides.
        save(1, "student1", MIDNIGHT.minusMinutes(1));
        save(1, "student1", MIDNIGHT.plusDays(1));
        reservations.flush();
    }

    private Reservation save(long room, String username, LocalDateTime start) {
        return reservations.save(Reservation.confirmed(room, username, start, start.plusHours(1), NOW));
    }

    @Test
    void listsOneDayInTimeOrder() throws Exception {
        mvc.perform(get("/api/admin/reservations").param("date", "2027-03-02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].startsAt").value("2027-03-02T09:00:00"))
                .andExpect(jsonPath("$[1].status").value("CANCELLED"))
                .andExpect(jsonPath("$[2].username").value("student1"));
    }

    @Test
    void combinesRoomAndStatusFilters() throws Exception {
        mvc.perform(get("/api/admin/reservations").param("date", "2027-03-02")
                        .param("roomId", "1").param("status", "CONFIRMED"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].startsAt").value("2027-03-02T14:00:00"));
    }

    @Test
    void closesAndReopensARoom() throws Exception {
        mvc.perform(post("/api/admin/rooms/1/close").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
        assertThat(rooms.findById(1L).orElseThrow().isActive()).isFalse();

        mvc.perform(post("/api/admin/rooms/1/reopen").with(csrf()))
                .andExpect(jsonPath("$.active").value(true));
        mvc.perform(post("/api/admin/rooms/999/close").with(csrf())).andExpect(status().isNotFound());
    }

    @Test
    void studentsAreRefused() throws Exception {
        mvc.perform(get("/api/admin/reservations").param("date", "2027-03-02").with(user("student1").roles("STUDENT")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/rooms/1/close").with(user("student1").roles("STUDENT")).with(csrf()))
                .andExpect(status().isForbidden());
        assertThat(rooms.findById(1L).orElseThrow().isActive()).isTrue();
    }
}
