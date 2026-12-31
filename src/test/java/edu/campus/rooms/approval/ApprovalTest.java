package edu.campus.rooms.approval;

import static edu.campus.rooms.shared.FixedClockConfig.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.rooms.booking.BookingService;
import edu.campus.rooms.reservation.Reservation;
import edu.campus.rooms.reservation.ReservationStatus;
import edu.campus.rooms.reservation.TimeSlot;
import edu.campus.rooms.room.RoomCategory;
import edu.campus.rooms.room.RoomRepository;
import edu.campus.rooms.shared.FixedClockConfig;

@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfig.class)
@Transactional
@WithMockUser(username = "admin", roles = "ADMIN")
class ApprovalTest {

    private static final TimeSlot SLOT = new TimeSlot(NOW.plusDays(1), NOW.plusDays(1).plusHours(1));

    @Autowired
    MockMvc mvc;

    @Autowired
    BookingService bookings;

    @Autowired
    RoomRepository rooms;

    private Long lab;
    private Reservation request;

    @BeforeEach
    void aStudentRequestsALaboratory() {
        lab = rooms.findByCategoryOrderByNameAsc(RoomCategory.LABORATORY).getFirst().getId();
        request = bookings.book(lab, "student1", SLOT);
    }

    private ResultActions decide(String decision) throws Exception {
        return mvc.perform(post("/api/admin/approvals/{id}/" + decision, request.getId()).with(csrf()));
    }

    @Test
    void approvingConfirmsTheRequestAndRecordsWhoDecided() throws Exception {
        mvc.perform(get("/api/admin/approvals")).andExpect(jsonPath("$", hasSize(1)));

        decide("approve").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CONFIRMED"));

        assertThat(request.getDecidedBy()).isEqualTo("admin");
        assertThat(request.getDecidedAt()).isEqualTo(NOW);
        mvc.perform(get("/api/admin/approvals")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void rejectingFreesTheSlotForOthers() throws Exception {
        decide("reject").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("REJECTED"));

        assertThat(bookings.book(lab, "student2", SLOT).getStatus()).isEqualTo(ReservationStatus.PENDING);
    }

    @Test
    void aDecisionIsFinal() throws Exception {
        decide("reject");

        decide("approve").andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("NOT_PENDING"));
        assertThat(request.getStatus()).isEqualTo(ReservationStatus.REJECTED);
    }

    @Test
    void theStudentCanWithdrawAPendingRequest() throws Exception {
        request.cancel("student1", NOW);

        decide("approve").andExpect(status().isConflict());
        assertThat(request.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }

    @Test
    void studentsCannotDecide() throws Exception {
        mvc.perform(post("/api/admin/approvals/{id}/approve", request.getId())
                        .with(user("student1").roles("STUDENT")).with(csrf()))
                .andExpect(status().isForbidden());
        assertThat(request.getStatus()).isEqualTo(ReservationStatus.PENDING);
    }

    @Test
    void anUnknownRequestIsReported() throws Exception {
        mvc.perform(post("/api/admin/approvals/999/approve").with(csrf())).andExpect(status().isNotFound());
    }
}
