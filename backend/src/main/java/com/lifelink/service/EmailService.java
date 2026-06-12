package com.lifelink.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${lifelink.frontend-url}")
    private String frontendUrl;

    public void sendVerificationEmail(String to, String token) {
        String link = frontendUrl + "/verify?token=" + token;
        send(to, "Welcome to LifeLink - Verify Your Email",
                "Thank you for registering with LifeLink.\n\nVerify your account: " + link + "\n\nThis link expires in 24 hours.");
    }

    public void sendAccountLockedEmail(String to) {
        send(to, "LifeLink Security Alert - Account Locked",
                "Your account has been temporarily locked for 15 minutes due to multiple failed login attempts.");
    }

    public void sendBloodRequestMatchEmail(String to, String bloodGroup, String city, String urgency) {
        send(to, "LifeLink - Matching Blood Request",
                "A blood request matching your profile is available.\nBlood Group: " + bloodGroup +
                        "\nCity: " + city + "\nUrgency: " + urgency);
    }

    public void sendDonorResponseEmail(String to, String maskedPhone) {
        send(to, "LifeLink - Donor Responded to Your Request",
                "A donor has responded to your blood request.\nMasked contact: " + maskedPhone +
                        "\nFull contact will be shared after admin approval.");
    }

    public void sendDonationReminderEmail(String to) {
        send(to, "LifeLink - Donation Eligibility Reminder",
                "You are now eligible to donate blood again. Thank you for your continued support!");
    }

    public void sendCriticalRequestEmail(String to, String bloodGroup, String city) {
        send(to, "LifeLink URGENT - Critical Blood Request",
                "CRITICAL blood request in your city.\nBlood Group: " + bloodGroup + "\nCity: " + city);
    }

    private void send(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (Exception ignored) {
            // Email delivery may be unavailable in local development
        }
    }
}
