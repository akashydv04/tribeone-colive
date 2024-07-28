package com.tribe.onecolive.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetOtp(String to, String otp) {
        String subject = "Password Reset Request";
        String content = "Hello,\n\n"
                + "You have requested to reset your password. Your OTP is: " + otp + "\n\n"
                + "If you did not request a password reset, please ignore this email.\n\n"
                + "Thank you,\nThe OneCoLive Team";

        sendEmail(to, subject, content);
    }

    private void sendEmail(String to, String subject, String content) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);
        mailSender.send(message);
    }
}
