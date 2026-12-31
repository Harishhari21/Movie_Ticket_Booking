package com.ciniticket.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.mail.from:}")
    private String fromAddress;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public EmailService(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

    public boolean isConfigured() {
        return mailSenderProvider.getIfAvailable() != null
                && mailUsername != null && !mailUsername.isBlank();
    }

    public void sendPasswordResetOtp(String toEmail, String otp) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null || mailUsername == null || mailUsername.isBlank()) {
            throw new IllegalStateException(
                    "Email service is not configured yet. Please contact support to reset your password.");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom((fromAddress != null && !fromAddress.isBlank()) ? fromAddress : mailUsername);
        message.setTo(toEmail);
        message.setSubject("Cini Ticket - Password Reset OTP");
        message.setText("Hello,\n\n"
                + "Your OTP to reset your Cini Ticket password is: " + otp + "\n\n"
                + "This OTP is valid for 10 minutes. Do not share it with anyone.\n"
                + "If you did not request this, please ignore this email.\n\n"
                + "Team Cini Ticket");
        mailSender.send(message);
        log.info("Password reset OTP email sent to {}", toEmail);
    }
}
