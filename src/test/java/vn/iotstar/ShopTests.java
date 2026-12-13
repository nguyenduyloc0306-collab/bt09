package vn.iotstar;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ShopTests {
    @Autowired MockMvc mvc;
    @Autowired UserDetailsService userDetailsService;
    @MockitoBean JavaMailSender mailSender;

    @Test
    void registerVerifyLogin() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("username", "sv01").param("email", "sv01@test.com")
                        .param("fullName", "Sinh Viên").param("password", "123456")
                        .param("confirmPassword", "123456"))
                .andExpect(status().is3xxRedirection());

        ArgumentCaptor<SimpleMailMessage> mail = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(mail.capture());
        var matcher = Pattern.compile("\\d{6}").matcher(mail.getValue().getText());
        assertTrue(matcher.find());

        mvc.perform(formLogin().user("sv01").password("123456")).andExpect(unauthenticated());
        mvc.perform(post("/verify-otp").with(csrf())
                        .param("email", "sv01@test.com").param("otp", matcher.group()))
                .andExpect(redirectedUrl("/login"));
        mvc.perform(formLogin().user("sv01").password("123456")).andExpect(authenticated());
    }

    @Test
    void adminPagesRender() throws Exception {
        var admin = user(userDetailsService.loadUserByUsername("admin"));
        for (String url : new String[] {"/", "/users", "/users/create", "/products", "/products/create"}) {
            mvc.perform(get(url).with(admin)).andExpect(status().isOk());
        }
    }

    @Test
    void publicPagesRender() throws Exception {
        for (String url : new String[] {"/", "/login", "/register", "/verify-otp",
                "/forgot-password", "/reset-password"}) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
    }
}
