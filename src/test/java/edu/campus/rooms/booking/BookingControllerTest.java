package edu.campus.rooms.booking;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.rooms.shared.FixedClockConfig;

@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfig.class)
@Transactional
@WithMockUser("student1")
class BookingControllerTest {

    @Autowired
    MockMvc mvc;

    private ResultActions send(String json) throws Exception {
        return mvc.perform(post("/api/reservations").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void createsAReservationForTheSignedInUser() throws Exception {
        send("""
                {"roomId": 1, "startsAt": "2027-03-02T10:00", "endsAt": "2027-03-02T11:00", "username": "admin"}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.username").value("student1"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void explainsWhichRuleWasBroken() throws Exception {
        send("""
                {"roomId": 1, "startsAt": "2027-03-02T11:00", "endsAt": "2027-03-02T10:00"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INTERVAL"));
    }

    @Test
    void refusesIncompleteRequests() throws Exception {
        send("{\"roomId\": 1}").andExpect(status().isBadRequest());
        send("not json").andExpect(status().isBadRequest());
    }
}
