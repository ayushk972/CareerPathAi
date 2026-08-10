package com.careerpath.student.choose.auth;

import org.springframework.stereotype.Service;

import com.careerpath.student.choose.auth.dto.AuthResponse;
import com.careerpath.student.choose.auth.dto.LoginRequest;
import com.careerpath.student.choose.auth.dto.RegisterRequest;
import com.careerpath.student.choose.config.JwtUtil;
import com.careerpath.student.choose.notification.NotificationService;
import com.careerpath.student.choose.notification.NotificationType;
import com.careerpath.student.choose.profile.ProfileService;
import com.careerpath.student.choose.user.AuthProvider;
import com.careerpath.student.choose.user.Role;
import com.careerpath.student.choose.user.User;
import com.careerpath.student.choose.user.UserRepository;
import com.careerpath.student.choose.auth.entity.PasswordResetOtp;
import com.careerpath.student.choose.auth.repo.PasswordResetOtpRepository;
import com.careerpath.student.choose.auth.service.EmailService;
import com.careerpath.student.choose.auth.dto.ForgotPasswordRequest;
import com.careerpath.student.choose.auth.dto.VerifyOtpRequest;
import com.careerpath.student.choose.auth.dto.ResetPasswordRequest;
import com.careerpath.student.choose.exception.RateLimitException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;
	private final ProfileService profileService;
	private final NotificationService notificationService;
	private final PasswordResetOtpRepository passwordResetOtpRepository;
	private final EmailService emailService;

	
	public AuthResponse register(RegisterRequest request) {
		// Check if email is already exists
		if(userRepository.existsByEmail(request.getEmail())) {
			throw new RuntimeException("Email already registered. Please use a different email.");
		}
		
		validatePassword(request.getPassword());
		
		//build new user
		User user = new User();
		user.setName(request.getName());
		user.setEmail(request.getEmail());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setCollege(request.getCollege());
		user.setBranch(request.getBranch());
		user.setYearOfStudy(request.getYearOfStudy());
		user.setCareerGoal(request.getCareerGoal());
		user.setRole(Role.student);
		user.setProvider(AuthProvider.LOCAL);
		user.setCreatedAt(LocalDateTime.now());
		
		//Save to database
		User savedUser = userRepository.save(user);
		
		profileService.createEmptyProfile(savedUser);
		
		// for first time notifications after account creation
		notificationService.createNotification(savedUser.getId(), "Welcome to CareerPath AI!🎉", "Your account has been created successfully. Start your journy towards your dream career.", NotificationType.GENERAL);
		

		
		//Generate JWT Token
		String token = jwtUtil.generateToken(user.getEmail());
		
		return new AuthResponse(
				token,
				user.getName(),
				user.getEmail(),
				user.getRole(),
				"Regitration succesful"
				);
		
	}
	
	public AuthResponse login(LoginRequest request) {
		
		//Find user by Email
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new RuntimeException("No account found with this email."));
		
		// Check if account uses OAuth2 login (password is null or provider is not LOCAL)
		if (user.getPassword() == null || user.getProvider() != AuthProvider.LOCAL) {
			throw new RuntimeException("This account is registered via " + user.getProvider() + " login. Please use OAuth2 to sign in.");
		}

		// Check password
		if(!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			throw new RuntimeException("Incorrect password, please try again.");
		}
		
		//Generate JWT Token
		String token = jwtUtil.generateToken(user.getEmail());
		
		return new AuthResponse(
				token,
				user.getName(),
				user.getEmail(),
				user.getRole(),
				"Login successful"
				);
	}

	@Transactional
	public void initiateForgotPassword(ForgotPasswordRequest request) {
		String email = request.getEmail();
		if (!userRepository.existsByEmail(email)) {
			throw new RuntimeException("No account found with this email.");
		}

		Optional<PasswordResetOtp> existingOtpOpt = passwordResetOtpRepository.findByEmail(email);
		if (existingOtpOpt.isPresent()) {
			PasswordResetOtp existingOtp = existingOtpOpt.get();
			if (existingOtp.getLastRequestedAt().isAfter(LocalDateTime.now().minusSeconds(60))) {
				throw new RateLimitException("Please wait at least 60 seconds before requesting a new OTP.");
			}
			passwordResetOtpRepository.deleteByEmail(email);
		}

		java.security.SecureRandom random = new java.security.SecureRandom();
		String otp = String.format("%06d", random.nextInt(1000000));

		PasswordResetOtp newOtp = PasswordResetOtp.builder()
				.email(email)
				.otp(otp)
				.expiryTime(LocalDateTime.now().plusMinutes(10))
				.isVerified(false)
				.lastRequestedAt(LocalDateTime.now())
				.build();
		passwordResetOtpRepository.save(newOtp);

		emailService.sendOtpEmail(email, otp);
	}

	@Transactional
	public void verifyOtp(VerifyOtpRequest request) {
		String email = request.getEmail();
		String otp = request.getOtp();

		PasswordResetOtp resetOtp = passwordResetOtpRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("No OTP found for this email."));

		if (!resetOtp.getOtp().equals(otp)) {
			throw new RuntimeException("Invalid OTP.");
		}

		if (resetOtp.getExpiryTime().isBefore(LocalDateTime.now())) {
			throw new RuntimeException("OTP has expired.");
		}

		resetOtp.setIsVerified(true);
		passwordResetOtpRepository.save(resetOtp);
	}

	@Transactional
	public void resetPassword(ResetPasswordRequest request) {
		String email = request.getEmail();
		String otp = request.getOtp();

		validatePassword(request.getNewPassword());

		PasswordResetOtp resetOtp = passwordResetOtpRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("No OTP verification record found."));

		if (!resetOtp.getOtp().equals(otp)) {
			throw new RuntimeException("Invalid OTP.");
		}

		if (resetOtp.getExpiryTime().isBefore(LocalDateTime.now())) {
			throw new RuntimeException("OTP has expired.");
		}

		if (!resetOtp.getIsVerified()) {
			throw new RuntimeException("OTP has not been verified yet.");
		}

		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found."));

		user.setPassword(passwordEncoder.encode(request.getNewPassword()));
		userRepository.save(user);

		passwordResetOtpRepository.delete(resetOtp);
	}

	private void validatePassword(String password) {
		if (password == null || password.length() < 8) {
			throw new RuntimeException("Password must contain at least 8 characters, including 1 uppercase letter, 1 lowercase letter, 1 number, and 1 special character.");
		}
		boolean hasUpper = false;
		boolean hasLower = false;
		boolean hasDigit = false;
		boolean hasSpecial = false;
		
		for (int i = 0; i < password.length(); i++) {
			char c = password.charAt(i);
			if (Character.isUpperCase(c)) {
				hasUpper = true;
			} else if (Character.isLowerCase(c)) {
				hasLower = true;
			} else if (Character.isDigit(c)) {
				hasDigit = true;
			} else if (!Character.isWhitespace(c)) {
				hasSpecial = true;
			}
		}
		
		if (!hasUpper || !hasLower || !hasDigit || !hasSpecial) {
			throw new RuntimeException("Password must contain at least 8 characters, including 1 uppercase letter, 1 lowercase letter, 1 number, and 1 special character.");
		}
	}
}
