package com.keshavnest.keshavnest.service;

import jakarta.mail.Message;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.activation.DataSource;
import jakarta.mail.util.ByteArrayDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

  @Autowired private final JavaMailSender mailSender;

  public EmailService(JavaMailSender mailSender) {
    this.mailSender = mailSender;
  }

  public void sendPasswordResetOtp(String to, String otp) {
    String subject = "Password Reset Request";
    String content =
        "Hello,\n\n"
            + "You have requested to reset your password. Your OTP is: "
            + otp
            + "\n\n"
            + "If you did not request a password reset, please ignore this email.\n\n"
            + "Thank you,\nThe OneCoLive Team";

    sendEmail(to, subject, content);
  }

  public void sendTenantOnboardingNotification(String emailId) {
    String subject = "🎉 Welcome to OneCoLive! Your Onboarding is Complete! 🎉";

    String selectedImage =
        "https://a0.muscache.com/im/pictures/user/User/original/331b678e-1923-4d64-a5a8-23e42c9f5ca2.jpeg?im_w=240&im_format=avif";

    String content =
        "<div style=\"font-family: Arial, sans-serif; color: #333;\">\n" // Overall styling
            + "<div style=\"background-color: #f8f8f8; padding: 20px; border-radius: 8px;\">\n" // Container
            + "<img src=\""
            + selectedImage
            + "\" alt=\"Welcome!\" style=\"max-width: 200px; display: block; margin: 0 auto;\"><br>" // Image
            + "<h2 style=\"color: #007bff; text-align: center;\">Welcome to OneCoLive!</h2>\n" // Blue heading
            + "<p>Hello,</p>\n"
            + "<p>We're thrilled to officially welcome you to the OneCoLive community! Your onboarding process is now complete.</p>\n"
            + "<div style=\"background-color: #e9ecef; padding: 15px; border-radius: 5px; margin-bottom: 15px;\">\n" // Credentials box
            + "<p style=\"font-weight: bold;\">Your Login Details:</p>\n"
            + "<p><strong>Login ID:</strong> "
            + emailId
            + "</p>\n"
            + "<p><strong>Temporary Password:</strong> <span style=\"color: red;\">TribeOne</span> (Please change this immediately after logging in)</p>\n" // Important note
            + "</div>\n"
            + "<p>To get started, simply log in to our app using the credentials above. We highly recommend changing your temporary password to something secure.</p>\n"
            + "<p>Need help or have questions? Our support team is here for you. Just reply to this email.</p>\n"
            + "<p style=\"margin-top: 20px; font-style: italic;\">Welcome aboard!<br>The OneCoLive Team</p>\n"
            + "</div>\n"
            + "</div>";

    sendEmail(emailId, subject, content);
  }

  public void sendInvoiceToTenant(String tenantEmail, String tenantName, String invoiceNumber, 
                                  String propertyName, String roomNumber, double amount, 
                                  byte[] pdfData, String pdfFileName) {
    String subject = "🧾 Your Rent Payment Invoice - " + invoiceNumber;
    
    String selectedImage = "https://a0.muscache.com/im/pictures/user/User/original/331b678e-1923-4d64-a5a8-23e42c9f5ca2.jpeg?im_w=240&im_format=avif";
    
    String content = "<div style=\"font-family: Arial, sans-serif; color: #333;\">\n" +
                     "<div style=\"background-color: #f8f8f8; padding: 20px; border-radius: 8px;\">\n" +
                     "<img src=\"" + selectedImage + "\" alt=\"OneCoLive\" style=\"max-width: 200px; display: block; margin: 0 auto;\"><br>" +
                     "<h2 style=\"color: #007bff; text-align: center;\">🧾 Rent Payment Invoice</h2>\n" +
                     "<p>Dear " + tenantName + ",</p>\n" +
                     "<p>Thank you for your rent payment! We're pleased to confirm that your payment has been successfully processed.</p>\n" +
                     "<div style=\"background-color: #e9ecef; padding: 15px; border-radius: 5px; margin-bottom: 15px;\">\n" +
                     "<p style=\"font-weight: bold;\">Invoice Details:</p>\n" +
                     "<p><strong>Invoice Number:</strong> " + invoiceNumber + "</p>\n" +
                     "<p><strong>Property:</strong> " + propertyName + "</p>\n" +
                     "<p><strong>Room:</strong> " + roomNumber + "</p>\n" +
                     "<p><strong>Amount:</strong> ₹" + String.format("%.2f", amount) + "</p>\n" +
                     "</div>\n" +
                     "<p>Please find your detailed invoice attached to this email for your records.</p>\n" +
                     "<p>If you have any questions about this invoice or need assistance, please don't hesitate to contact our support team.</p>\n" +
                     "<p style=\"margin-top: 20px; font-style: italic;\">Thank you for being a valued member of OneCoLive!<br>The OneCoLive Team</p>\n" +
                     "</div>\n" +
                     "</div>";
    
    sendEmailWithAttachment(tenantEmail, subject, content, pdfData, pdfFileName, "application/pdf");
  }

  public void sendInvoiceToOwner(String ownerEmail, String ownerName, String tenantName, 
                                 String invoiceNumber, String propertyName, String roomNumber, 
                                 double amount, byte[] pdfData, String pdfFileName) {
    String subject = "💰 Rent Payment Received - Invoice " + invoiceNumber;
    
    String selectedImage = "https://a0.muscache.com/im/pictures/user/User/original/331b678e-1923-4d64-a5a8-23e42c9f5ca2.jpeg?im_w=240&im_format=avif";
    
    String content = "<div style=\"font-family: Arial, sans-serif; color: #333;\">\n" +
                     "<div style=\"background-color: #f8f8f8; padding: 20px; border-radius: 8px;\">\n" +
                     "<img src=\"" + selectedImage + "\" alt=\"OneCoLive\" style=\"max-width: 200px; display: block; margin: 0 auto;\"><br>" +
                     "<h2 style=\"color: #28a745; text-align: center;\">💰 Rent Payment Received</h2>\n" +
                     "<p>Dear " + ownerName + ",</p>\n" +
                     "<p>Great news! We've received a rent payment for one of your properties. Here are the details:</p>\n" +
                     "<div style=\"background-color: #e9ecef; padding: 15px; border-radius: 5px; margin-bottom: 15px;\">\n" +
                     "<p style=\"font-weight: bold;\">Payment Details:</p>\n" +
                     "<p><strong>Tenant:</strong> " + tenantName + "</p>\n" +
                     "<p><strong>Invoice Number:</strong> " + invoiceNumber + "</p>\n" +
                     "<p><strong>Property:</strong> " + propertyName + "</p>\n" +
                     "<p><strong>Room:</strong> " + roomNumber + "</p>\n" +
                     "<p><strong>Amount Received:</strong> ₹" + String.format("%.2f", amount) + "</p>\n" +
                     "</div>\n" +
                     "<p>The detailed invoice is attached to this email for your records and accounting purposes.</p>\n" +
                     "<p>The payment has been processed and will be transferred to your account as per our agreement.</p>\n" +
                     "<p>If you have any questions or need additional information, please feel free to contact us.</p>\n" +
                     "<p style=\"margin-top: 20px; font-style: italic;\">Thank you for partnering with OneCoLive!<br>The OneCoLive Team</p>\n" +
                     "</div>\n" +
                     "</div>";
    
    sendEmailWithAttachment(ownerEmail, subject, content, pdfData, pdfFileName, "application/pdf");
  }

  public void sendEmail(String to, String subject, String content) {
    try {
      MimeMessage message = mailSender.createMimeMessage(); // Create a MimeMessage object
      message.setFrom(new InternetAddress("akashydv04@gmail.com")); // Set sender address
      message.addRecipient(
          Message.RecipientType.TO, new InternetAddress(to)); // Set recipient address
      message.setSubject(subject); // Set subject

      MimeMultipart multipart = new MimeMultipart(); // Create a multipart message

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

  public void sendEmailWithAttachment(String to, String subject, String content, 
                                      byte[] attachmentData, String attachmentName, String mimeType) {
    try {
      MimeMessage message = mailSender.createMimeMessage();
      message.setFrom(new InternetAddress("akashydv04@gmail.com"));
      message.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
      message.setSubject(subject);

      MimeMultipart multipart = new MimeMultipart();

      // Create HTML body part
      MimeBodyPart htmlPart = new MimeBodyPart();
      htmlPart.setContent(content, "text/html");
      multipart.addBodyPart(htmlPart);

      // Create attachment part
      if (attachmentData != null && attachmentData.length > 0) {
        MimeBodyPart attachmentPart = new MimeBodyPart();
        DataSource dataSource = new ByteArrayDataSource(attachmentData, mimeType);
        attachmentPart.setDataHandler(new jakarta.activation.DataHandler(dataSource));
        attachmentPart.setFileName(attachmentName);
        multipart.addBodyPart(attachmentPart);
      }

      message.setContent(multipart);
      mailSender.send(message);
      System.out.println("Email with attachment sent successfully to: " + to);
    } catch (Exception e) {
      System.err.println("Error sending email with attachment: " + e.getMessage());
      e.printStackTrace();
    }
  }
}
