package com.ciniticket.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends transactional email.
 *
 * Preferred path: Brevo HTTP API (POST https://api.brevo.com/v3/smtp/email)
 * when BREVO_API_KEY / brevo.api.key is configured. This works on hosts that
 * block outbound SMTP ports (for example Render's free tier).
 *
 * Fallback: existing JavaMailSender SMTP path when no Brevo API key is set.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";
    private static final String SENDER_NAME = "Cini Ticket";
    private static final String SUBJECT = "Cini Ticket - Password Reset OTP";

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${app.mail.from:${APP_MAIL_FROM:}}")
    private String fromAddress;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${brevo.api.key:${BREVO_API_KEY:}}")
    private String brevoApiKey;

    public EmailService(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

    public boolean isConfigured() {
        return isBrevoConfigured() || isSmtpConfigured();
    }

    public void sendPasswordResetOtp(String toEmail, String otp) {
        String text = "Hello,\n\n"
                + "Your OTP to reset your Cini Ticket password is: " + otp + "\n\n"
                + "This OTP is valid for 10 minutes. Do not share it with anyone.\n"
                + "If you did not request this, please ignore this email.\n\n"
                + "Team Cini Ticket";

        if (isBrevoConfigured()) {
            sendViaBrevoApi(toEmail, text);
        } else if (isSmtpConfigured()) {
            sendViaSmtp(toEmail, text);
        } else {
            throw new IllegalStateException(
                    "Email service is not configured yet. Please contact support to reset your password.");
        }
        log.info("Password reset OTP email sent to {}", toEmail);
    }

    private boolean isBrevoConfigured() {
        return brevoApiKey != null && !brevoApiKey.isBlank() && !resolveFromAddress().isBlank();
    }

    private boolean isSmtpConfigured() {
        return mailSenderProvider.getIfAvailable() != null
                && mailUsername != null && !mailUsername.isBlank();
    }

    private String resolveFromAddress() {
        if (fromAddress != null && !fromAddress.isBlank()) {
            return fromAddress.trim();
        }
        return (mailUsername != null) ? mailUsername.trim() : "";
    }

    private void sendViaBrevoApi(String toEmail, String text) {
        String payload = "{"
                + "\"sender\":{\"name\":\"" + escapeJson(SENDER_NAME)
                + "\",\"email\":\"" + escapeJson(resolveFromAddress()) + "\"},"
                + "\"to\":[{\"email\":\"" + escapeJson(toEmail) + "\"}],"
                + "\"subject\":\"" + escapeJson(SUBJECT) + "\","
                + "\"textContent\":\"" + escapeJson(text) + "\""
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BREVO_API_URL))
                .timeout(Duration.ofSeconds(20))
                .header("accept", "application/json")
                .header("content-type", "application/json")
                .header("api-key", brevoApiKey.trim())
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        try {
            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status < 200 || status >= 300) {
                log.error("Brevo API email send failed with status {}: {}", status, response.body());
                throw new IllegalStateException(
                        "Email service is not configured yet. Please contact support to reset your password.");
            }
        } catch (IllegalStateException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Brevo API email send interrupted", e);
            throw new IllegalStateException(
                    "Email service is not configured yet. Please contact support to reset your password.");
        } catch (Exception e) {
            log.error("Brevo API email send failed", e);
            throw new IllegalStateException(
                    "Email service is not configured yet. Please contact support to reset your password.");
        }
    }

    private void sendViaSmtp(String toEmail, String text) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(resolveFromAddress());
        message.setTo(toEmail);
        message.setSubject(SUBJECT);
        message.setText(text);
        mailSender.send(message);
    }

    private static String escapeJson(String value) {
        StringBuilder out = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                default -> {
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        return out.toString();
    }
}
