package edu.campus.rooms.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    AppUserRepository users;

    @Test
    void healthIsPublicButTheApiIsNot() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/").accept(MediaType.TEXT_HTML)).andExpect(status().is3xxRedirection());
    }

    @Test
    void reportsTheSignedInUser() throws Exception {
        mvc.perform(get("/api/me").with(httpBasic("student1", DemoUsers.PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("student1"))
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @Test
    void refusesAWrongPassword() throws Exception {
        mvc.perform(formLogin().user("student1").password("wrong")).andExpect(unauthenticated());
        mvc.perform(formLogin().user("student1").password(DemoUsers.PASSWORD))
                .andExpect(authenticated().withUsername("student1"));
    }

    @Test
    void keepsStudentsOutOfTheAdminApi() throws Exception {
        mvc.perform(get("/api/admin/anything").with(httpBasic("student1", DemoUsers.PASSWORD)))
                .andExpect(status().isForbidden());
        // Passes the role check, then finds no such page.
        mvc.perform(get("/api/admin/anything").with(httpBasic("admin", DemoUsers.PASSWORD)))
                .andExpect(status().isNotFound());
    }

    @Test
    void storesOnlyPasswordHashes() {
        assertThat(users.findById("student1").orElseThrow().getPasswordHash())
                .startsWith("{bcrypt}")
                .doesNotContain(DemoUsers.PASSWORD);
    }
}
