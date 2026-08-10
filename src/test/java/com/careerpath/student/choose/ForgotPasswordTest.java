package com.careerpath.student.choose;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.careerpath.student.choose.auth.AuthController;
import com.careerpath.student.choose.auth.dto.ForgotPasswordRequest;
import com.careerpath.student.choose.auth.dto.ResetPasswordRequest;
import com.careerpath.student.choose.auth.dto.VerifyOtpRequest;
import com.careerpath.student.choose.auth.entity.PasswordResetOtp;
import com.careerpath.student.choose.auth.repo.PasswordResetOtpRepository;
import com.careerpath.student.choose.user.AuthProvider;
import com.careerpath.student.choose.user.Role;
import com.careerpath.student.choose.user.User;
import com.careerpath.student.choose.user.UserRepository;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ForgotPasswordTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        public JavaMailSender javaMailSender() {
            return mock(JavaMailSender.class);
        }
    }

    @Autowired
    private AuthController authController;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetOtpRepository otpRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JavaMailSender mailSender;

    @BeforeEach
    void setUp() {
        reset(mailSender);
    }

    private User createTestUser() {
        String email = "test_user_" + UUID.randomUUID() + "@gmail.com";
        User user = User.builder()
                .name("OTP Test User")
                .email(email)
                .password(passwordEncoder.encode("oldPassword123"))
                .provider(AuthProvider.LOCAL)
                .role(Role.student)
                .createdAt(LocalDateTime.now())
                .build();
        return userRepository.save(user);
    }

    @Test
    @SuppressWarnings("unchecked")
    void testForgotPassword_UserNotFound() {
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("notfound@gmail.com");

        ResponseEntity<?> response = authController.forgotPassword(request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        Map<String, String> body = (Map<String, String>) response.getBody();
        assertNotNull(body);
        assertEquals("No account found with this email.", body.get("error"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testForgotPassword_SuccessAndRateLimit() {
        User user = createTestUser();
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail(user.getEmail());

        // First OTP request should succeed
        ResponseEntity<?> response = authController.forgotPassword(request);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        Map<String, String> body = (Map<String, String>) response.getBody();
        assertNotNull(body);
        assertEquals("OTP sent successfully to email.", body.get("message"));

        // Verify OTP was stored
        Optional<PasswordResetOtp> otpOpt = otpRepository.findByEmail(user.getEmail());
        assertTrue(otpOpt.isPresent());
        assertEquals(6, otpOpt.get().getOtp().length());
        assertFalse(otpOpt.get().getIsVerified());
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));

        // Immediate duplicate request should fail with 429 Too Many Requests
        ResponseEntity<?> duplicateResponse = authController.forgotPassword(request);
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, duplicateResponse.getStatusCode());

        Map<String, String> duplicateBody = (Map<String, String>) duplicateResponse.getBody();
        assertNotNull(duplicateBody);
        assertEquals("Please wait at least 60 seconds before requesting a new OTP.", duplicateBody.get("error"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testVerifyOtp_InvalidOtp() {
        User user = createTestUser();
        PasswordResetOtp resetOtp = PasswordResetOtp.builder()
                .email(user.getEmail())
                .otp("123456")
                .expiryTime(LocalDateTime.now().plusMinutes(10))
                .isVerified(false)
                .lastRequestedAt(LocalDateTime.now())
                .build();
        otpRepository.save(resetOtp);

        VerifyOtpRequest request = new VerifyOtpRequest();
        request.setEmail(user.getEmail());
        request.setOtp("654321"); // wrong OTP

        ResponseEntity<?> response = authController.verifyOtp(request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        Map<String, String> body = (Map<String, String>) response.getBody();
        assertNotNull(body);
        assertEquals("Invalid OTP.", body.get("error"));

        Optional<PasswordResetOtp> updatedOtp = otpRepository.findByEmail(user.getEmail());
        assertTrue(updatedOtp.isPresent());
        assertFalse(updatedOtp.get().getIsVerified());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testVerifyOtp_ExpiredOtp() {
        User user = createTestUser();
        PasswordResetOtp resetOtp = PasswordResetOtp.builder()
                .email(user.getEmail())
                .otp("123456")
                .expiryTime(LocalDateTime.now().minusMinutes(1)) // expired 1 minute ago
                .isVerified(false)
                .lastRequestedAt(LocalDateTime.now())
                .build();
        otpRepository.save(resetOtp);

        VerifyOtpRequest request = new VerifyOtpRequest();
        request.setEmail(user.getEmail());
        request.setOtp("123456");

        ResponseEntity<?> response = authController.verifyOtp(request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        Map<String, String> body = (Map<String, String>) response.getBody();
        assertNotNull(body);
        assertEquals("OTP has expired.", body.get("error"));

        Optional<PasswordResetOtp> updatedOtp = otpRepository.findByEmail(user.getEmail());
        assertTrue(updatedOtp.isPresent());
        assertFalse(updatedOtp.get().getIsVerified());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testVerifyOtp_Success() {
        User user = createTestUser();
        PasswordResetOtp resetOtp = PasswordResetOtp.builder()
                .email(user.getEmail())
                .otp("123456")
                .expiryTime(LocalDateTime.now().plusMinutes(10))
                .isVerified(false)
                .lastRequestedAt(LocalDateTime.now())
                .build();
        otpRepository.save(resetOtp);

        VerifyOtpRequest request = new VerifyOtpRequest();
        request.setEmail(user.getEmail());
        request.setOtp("123456");

        ResponseEntity<?> response = authController.verifyOtp(request);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        Map<String, String> body = (Map<String, String>) response.getBody();
        assertNotNull(body);
        assertEquals("OTP verified successfully.", body.get("message"));

        Optional<PasswordResetOtp> updatedOtp = otpRepository.findByEmail(user.getEmail());
        assertTrue(updatedOtp.isPresent());
        assertTrue(updatedOtp.get().getIsVerified());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testResetPassword_WithoutVerification() {
        User user = createTestUser();
        PasswordResetOtp resetOtp = PasswordResetOtp.builder()
                .email(user.getEmail())
                .otp("123456")
                .expiryTime(LocalDateTime.now().plusMinutes(10))
                .isVerified(false) // not verified
                .lastRequestedAt(LocalDateTime.now())
                .build();
        otpRepository.save(resetOtp);

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setEmail(user.getEmail());
        request.setOtp("123456");
        request.setNewPassword("newPassword123!");

        ResponseEntity<?> response = authController.resetPassword(request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        Map<String, String> body = (Map<String, String>) response.getBody();
        assertNotNull(body);
        assertEquals("OTP has not been verified yet.", body.get("error"));

        // Verify password is still the old one
        User dbUser = userRepository.findByEmail(user.getEmail()).orElseThrow();
        assertTrue(passwordEncoder.matches("oldPassword123", dbUser.getPassword()));
        assertFalse(passwordEncoder.matches("newPassword123!", dbUser.getPassword()));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testResetPassword_Success() {
        User user = createTestUser();
        PasswordResetOtp resetOtp = PasswordResetOtp.builder()
                .email(user.getEmail())
                .otp("123456")
                .expiryTime(LocalDateTime.now().plusMinutes(10))
                .isVerified(true) // pre-verified
                .lastRequestedAt(LocalDateTime.now())
                .build();
        otpRepository.save(resetOtp);

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setEmail(user.getEmail());
        request.setOtp("123456");
        request.setNewPassword("newPassword123!");

        ResponseEntity<?> response = authController.resetPassword(request);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        Map<String, String> body = (Map<String, String>) response.getBody();
        assertNotNull(body);
        assertEquals("Password reset successfully.", body.get("message"));

        // Verify password is now updated to the new password
        User dbUser = userRepository.findByEmail(user.getEmail()).orElseThrow();
        assertTrue(passwordEncoder.matches("newPassword123!", dbUser.getPassword()));

        // Verify OTP record is deleted/cleaned up
        Optional<PasswordResetOtp> otpOpt = otpRepository.findByEmail(user.getEmail());
        assertFalse(otpOpt.isPresent());
    }
}
