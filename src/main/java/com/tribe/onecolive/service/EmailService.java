package com.tribe.onecolive.service;

import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import jakarta.mail.Message;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

@Service
public class EmailService {

    @Autowired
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


public void sendTenantOnboardingNotification(String emailId) {
    String subject = "🎉 Welcome to OneCoLive! Your Onboarding is Complete! 🎉";

    // Array of fun welcome images (replace with actual image URLs)
    String[] welcomeImages = {
            "https://i.pinimg.com/originals/09/2b/c9/092bc98b824c45664a754b2b64417772.gif", // Example 1 (replace!)
            "https://media.tenor.com/images/99068069818b763606cf72c47f794405/tenor.gif", // Example 2 (replace!)
            "https://media.tenor.com/images/154498e89547b454687707436b76176a/tenor.gif", // Example 3 (replace!)
            "https://media.tenor.com/images/50630659695e1d51a667b5791789c670/tenor.gif" // Example 4 (replace!)
            // Add more image URLs here
    };

    Random random = new Random();
    int randomIndex = random.nextInt(welcomeImages.length);
    String selectedImage = "https://a0.muscache.com/im/pictures/user/User/original/331b678e-1923-4d64-a5a8-23e42c9f5ca2.jpeg?im_w=240&im_format=avif";


    String content = "<div style=\"font-family: Arial, sans-serif; color: #333;\">\n" // Overall styling
            + "<div style=\"background-color: #f8f8f8; padding: 20px; border-radius: 8px;\">\n" // Container
            + "<img src=\"" + selectedImage + "\" alt=\"Welcome!\" style=\"max-width: 200px; display: block; margin: 0 auto;\"><br>" // Image
            + "<h2 style=\"color: #007bff; text-align: center;\">Welcome to OneCoLive!</h2>\n" // Blue heading
            + "<p>Hello,</p>\n"
            + "<p>We're thrilled to officially welcome you to the OneCoLive community! Your onboarding process is now complete.</p>\n"
            + "<div style=\"background-color: #e9ecef; padding: 15px; border-radius: 5px; margin-bottom: 15px;\">\n" // Credentials box
            + "<p style=\"font-weight: bold;\">Your Login Details:</p>\n"
            + "<p><strong>Login ID:</strong> " + emailId + "</p>\n"
            + "<p><strong>Temporary Password:</strong> <span style=\"color: red;\">TribeOne</span> (Please change this immediately after logging in)</p>\n" // Important note
            + "</div>\n"
            + "<p>To get started, simply log in to our app using the credentials above. We highly recommend changing your temporary password to something secure.</p>\n"
            + "<p>Need help or have questions? Our support team is here for you. Just reply to this email.</p>\n"
            + "<p style=\"margin-top: 20px; font-style: italic;\">Welcome aboard!<br>The OneCoLive Team</p>\n"
            + "</div>\n"
            + "</div>";

    sendEmail(emailId, subject, content);
}
    

    public void sendEmail(String to, String subject, String content) {
    try {
        MimeMessage message = mailSender.createMimeMessage(); // Create a MimeMessage object
        message.setFrom(new InternetAddress("akashydv04@gmail.com")); // Set sender address
        message.addRecipient(Message.RecipientType.TO, new InternetAddress(to)); // Set recipient address
        message.setSubject(subject); // Set subject

        MimeMultipart multipart = new MimeMultipart(); // Create a multipart message

        // Create a text body part for fallback (optional)
        // MimeBodyPart textPart = new MimeBodyPart();
        // textPart.setContent(content, "text/plain"); // Set plain text content
        // multipart.addBodyPart(textPart);

        // Create an HTML body part
        MimeBodyPart htmlPart = new MimeBodyPart();
        htmlPart.setContent(content, "text/html"); // Set HTML content
        multipart.addBodyPart(htmlPart);

        message.setContent(multipart); // Set the multipart message to the MimeMessage

        mailSender.send(message); // Send the email
        System.out.println("Email sent successfully!");
    } catch (Exception e) {
        System.err.println("Error sending email: " + e.getMessage());
    }
}
}
