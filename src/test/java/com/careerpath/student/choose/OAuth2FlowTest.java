package com.careerpath.student.choose;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.careerpath.student.choose.auth.AuthService;
import com.careerpath.student.choose.auth.dto.LoginRequest;
import com.careerpath.student.choose.config.OAuth2SuccessHandler;
import com.careerpath.student.choose.user.AuthProvider;
import com.careerpath.student.choose.user.User;
import com.careerpath.student.choose.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class OAuth2FlowTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OAuth2SuccessHandler oAuth2SuccessHandler;

    @Autowired
    private AuthService authService;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        jdbcTemplate.execute("ALTER TABLE users MODIFY password VARCHAR(255) NULL;");
    }

    @Test
    void testOAuth2Login_Google_NewUserRegistration() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        String email = "google_user_" + UUID.randomUUID() + "@gmail.com";

        // Mock Google OAuth attributes
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("email", email);
        attributes.put("name", "Google Explorer");

        OAuth2User principal = new DefaultOAuth2User(
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")),
            attributes,
            "email"
        );

        OAuth2AuthenticationToken authentication = new OAuth2AuthenticationToken(
            principal,
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")),
            "google"
        );

        oAuth2SuccessHandler.onAuthenticationSuccess(request, response, authentication);

        // Verify user was registered in DB with correct default fields
        Optional<User> userOpt = userRepository.findByEmail(email);
        assertTrue(userOpt.isPresent());
        User user = userOpt.get();
        assertEquals("Google Explorer", user.getName());
        assertNull(user.getPassword());
        assertEquals(AuthProvider.GOOGLE, user.getProvider());
    }

    @Test
    void testOAuth2Login_GitHub_AccountMergeAndBlockLocalLogin() throws Exception {
        String email = "github_user_" + UUID.randomUUID() + "@gmail.com";

        // Pre-register user locally
        User localUser = User.builder()
            .name("Local User")
            .email(email)
            .password("some_hashed_password")
            .provider(AuthProvider.LOCAL)
            .role(com.careerpath.student.choose.user.Role.student)
            .build();
        userRepository.save(localUser);

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        // Mock GitHub OAuth attributes
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("login", "github_login");
        attributes.put("email", email);
        attributes.put("name", "GitHub User");

        OAuth2User principal = new DefaultOAuth2User(
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")),
            attributes,
            "login"
        );

        OAuth2AuthenticationToken authentication = new OAuth2AuthenticationToken(
            principal,
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")),
            "github"
        );

        oAuth2SuccessHandler.onAuthenticationSuccess(request, response, authentication);

        // Verify the user was merged (provider changed to GITHUB, password remains)
        Optional<User> userOpt = userRepository.findByEmail(email);
        assertTrue(userOpt.isPresent());
        User user = userOpt.get();
        assertEquals(AuthProvider.GITHUB, user.getProvider());
        assertNotNull(user.getPassword());

        // Verify local login is blocked for this OAuth user
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail(email);
        loginRequest.setPassword("some_hashed_password");

        Exception exception = assertThrows(RuntimeException.class, () -> {
            authService.login(loginRequest);
        });

        assertTrue(exception.getMessage().contains("Please use OAuth2 to sign in"));
    }
}
