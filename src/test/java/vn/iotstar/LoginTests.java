package vn.iotstar;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class LoginTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loginByUsername() throws Exception {
        mockMvc.perform(formLogin("/login").user("user01").password("123456"))
                .andExpect(authenticated().withUsername("user01"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void loginByEmail() throws Exception {
        mockMvc.perform(formLogin("/login").user("user01@gmail.com").password("123456"))
                .andExpect(authenticated().withUsername("user01"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void wrongPassword() throws Exception {
        mockMvc.perform(formLogin("/login").user("user01").password("sai"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error=true"));
    }
}
