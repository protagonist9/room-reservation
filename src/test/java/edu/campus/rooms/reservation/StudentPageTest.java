package edu.campus.rooms.reservation;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StudentPageTest {

    @Autowired
    MockMvc mvc;

    @Test
    void visitorsAreSentToTheSignInPage() throws Exception {
        mvc.perform(get("/index.html").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void theBookingPageAndItsScriptsAreServed() throws Exception {
        mvc.perform(get("/index.html").with(user("student1")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"booking\"")));
        mvc.perform(get("/student.js").with(user("student1"))).andExpect(status().isOk());
        mvc.perform(get("/api.js").with(user("student1"))).andExpect(status().isOk());
    }
}
