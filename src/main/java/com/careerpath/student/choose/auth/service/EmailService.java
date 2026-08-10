package com.careerpath.student.choose.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendOtpEmail(String toEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Your CareerPath AI Password Reset OTP");
        
        String emailBody = "Hello,\n\n"
            + "You requested a password reset for your CareerPath AI account. "
            + "Please use the following One-Time Password (OTP) to complete the verification:\n\n"
            + "OTP: " + otp + "\n\n"
            + "This OTP is valid for 10 minutes. If you did not request this, please ignore this email.\n\n"
            + "Best regards,\n"
            + "The CareerPath AI Team";

        message.setText(emailBody);
        mailSender.send(message);
    }
}
