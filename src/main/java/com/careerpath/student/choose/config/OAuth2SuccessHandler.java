package com.careerpath.student.choose.config;

import com.careerpath.student.choose.notification.NotificationService;
import com.careerpath.student.choose.notification.NotificationType;
import com.careerpath.student.choose.profile.ProfileService;
import com.careerpath.student.choose.user.AuthProvider;
import com.careerpath.student.choose.user.Role;
import com.careerpath.student.choose.user.User;
import com.careerpath.student.choose.user.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final ProfileService profileService;
    private final NotificationService notificationService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        if (response.isCommitted()) {
            return;
        }

        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        String registrationId = oauthToken.getAuthorizedClientRegistrationId();
        OAuth2User oAuth2User = oauthToken.getPrincipal();
        Map<String, Object> attributes = oAuth2User.getAttributes();

        String email = null;
        String name = null;
        AuthProvider provider = AuthProvider.LOCAL;

        if ("google".equalsIgnoreCase(registrationId)) {
            email = (String) attributes.get("email");
            name = (String) attributes.get("name");
            provider = AuthProvider.GOOGLE;
        } else if ("github".equalsIgnoreCase(registrationId)) {
            email = (String) attributes.get("email");
            name = (String) attributes.get("name");
            if (name == null) {
                name = (String) attributes.get("login");
            }
            if (email == null) {
                email = attributes.get("login") + "@github.com";
            }
            provider = AuthProvider.GITHUB;
        }

        if (email == null) {
            throw new ServletException("Email not found from OAuth2 provider");
        }

        AuthProvider finalProvider = provider;
        String finalName = name != null ? name : "OAuth User";
        String finalEmail = email;

        User user = userRepository.findByEmail(finalEmail)
            .map(existingUser -> {
                // Merge account provider
                if (existingUser.getProvider() == null || existingUser.getProvider() == AuthProvider.LOCAL) {
                    existingUser.setProvider(finalProvider);
                    userRepository.save(existingUser);
                }
                return existingUser;
            })
            .orElseGet(() -> {
                User newUser = User.builder()
                    .name(finalName)
                    .email(finalEmail)
                    .role(Role.student)
                    .provider(finalProvider)
                    .createdAt(LocalDateTime.now())
                    .build();
                User saved = userRepository.save(newUser);
                profileService.createEmptyProfile(saved);
                notificationService.createNotification(saved.getId(), "Welcome to CareerPath AI!🎉",
                    "Your account has been created successfully via " + finalProvider + ".", NotificationType.GENERAL);
                return saved;
            });

        String token = jwtUtil.generateToken(user.getEmail());

        String targetUrl = UriComponentsBuilder.fromUriString("http://localhost:5173/oauth2/redirect")
            .queryParam("token", token)
            .queryParam("name", user.getName())
            .queryParam("email", user.getEmail())
            .queryParam("role", user.getRole().name())
            .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
