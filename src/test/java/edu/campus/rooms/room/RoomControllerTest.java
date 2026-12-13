package edu.campus.rooms.room;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/** Integration test: HTTP, JPA mapping and the V1 migration together. */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser("student1")
class RoomControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void listsAllRoomsByName() throws Exception {
        mvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].name").value("Chemistry Lab"))
                .andExpect(jsonPath("$[0].category").value("LABORATORY"))
                .andExpect(jsonPath("$[0].capacity").value(16))
                .andExpect(jsonPath("$[0].active").value(true));
    }

    @Test
    void filtersByCategory() throws Exception {
        mvc.perform(get("/api/rooms").param("category", "LABORATORY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", contains("Chemistry Lab", "Electronics Lab")));
    }

    @Test
    void rejectsAnUnknownCategory() throws Exception {
        mvc.perform(get("/api/rooms").param("category", "POOL"))
                .andExpect(status().isBadRequest());
    }
}
