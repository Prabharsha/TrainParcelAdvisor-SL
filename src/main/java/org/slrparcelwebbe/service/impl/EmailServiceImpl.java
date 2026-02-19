package org.slrparcelwebbe.service.impl;

import org.slrparcelwebbe.service.EmailService;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import java.util.Base64;

@Service
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendBookingConfirmation(String trackingNumber, String senderEmail, String receiverEmail,
                                      String senderName, String receiverName, String trainNumber,
                                      String startingDestination, String destination, double totalCharge,
                                      BufferedImage qrCodeImage) {
        try {
            // Convert QR code to base64
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(qrCodeImage, "png", baos);
            String qrCodeBase64 = Base64.getEncoder().encodeToString(baos.toByteArray());

            // Send email to sender
            MimeMessage senderMessage = mailSender.createMimeMessage();
            MimeMessageHelper senderHelper = new MimeMessageHelper(senderMessage, true);
            senderHelper.setTo(senderEmail);
            senderHelper.setSubject("SLR Parcel Booking Confirmation");
            senderHelper.setText(String.format(
                "<html><body>" +
                "<h2>Dear %s,</h2>" +
                "<p>Your parcel booking has been confirmed!</p>" +
                "<p>Scan the QR code below to view your parcel details:</p>" +
                "<img src='data:image/png;base64,%s' alt='QR Code' style='display:block; margin:20px auto;'/>" +
                "<p>Thank you for choosing SLR Parcel Service!</p>" +
                "<p>Best regards,<br>SLR Parcel Team</p>" +
                "</body></html>",
                senderName, qrCodeBase64
            ), true);
            mailSender.send(senderMessage);

            // Send email to receiver
            MimeMessage receiverMessage = mailSender.createMimeMessage();
            MimeMessageHelper receiverHelper = new MimeMessageHelper(receiverMessage, true);
            receiverHelper.setTo(receiverEmail);
            receiverHelper.setSubject("SLR Parcel Delivery Notification");
            receiverHelper.setText(String.format(
                "<html><body>" +
                "<h2>Dear %s,</h2>" +
                "<p>A parcel has been booked for delivery to you!</p>" +
                "<p>Scan the QR code below to view the parcel details:</p>" +
                "<img src='data:image/png;base64,%s' alt='QR Code' style='display:block; margin:20px auto;'/>" +
                "<p>Please be ready to receive the parcel.</p>" +
                "<p>Best regards,<br>SLR Parcel Team</p>" +
                "</body></html>",
                receiverName, qrCodeBase64
            ), true);
            mailSender.send(receiverMessage);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendStatusUpdateNotification(String trackingNumber, String senderEmail, String receiverEmail,
                                          String senderName, String receiverName, String status,
                                          String remarks) {
        try {
            // Send email to sender
            MimeMessage senderMessage = mailSender.createMimeMessage();
            MimeMessageHelper senderHelper = new MimeMessageHelper(senderMessage, true);
            senderHelper.setTo(senderEmail);
            senderHelper.setSubject("SLR Parcel Status Update");
            senderHelper.setText(String.format(
                "<html><body>" +
                "<h2>Dear %s,</h2>" +
                "<p>Your parcel status has been updated!</p>" +
                "<p><strong>Tracking Number:</strong> %s</p>" +
                "<p><strong>New Status:</strong> %s</p>" +
                "<p><strong>Remarks:</strong> %s</p>" +
                "<p>Thank you for choosing SLR Parcel Service!</p>" +
                "<p>Best regards,<br>SLR Parcel Team</p>" +
                "</body></html>",
                senderName, trackingNumber, status, remarks != null ? remarks : "No remarks provided"
            ), true);
            mailSender.send(senderMessage);

            // Send email to receiver
            MimeMessage receiverMessage = mailSender.createMimeMessage();
            MimeMessageHelper receiverHelper = new MimeMessageHelper(receiverMessage, true);
            receiverHelper.setTo(receiverEmail);
            receiverHelper.setSubject("SLR Parcel Status Update");
            receiverHelper.setText(String.format(
                "<html><body>" +
                "<h2>Dear %s,</h2>" +
                "<p>The status of your incoming parcel has been updated!</p>" +
                "<p><strong>Tracking Number:</strong> %s</p>" +
                "<p><strong>New Status:</strong> %s</p>" +
                "<p><strong>Remarks:</strong> %s</p>" +
                "<p>Please be ready to receive the parcel.</p>" +
                "<p>Best regards,<br>SLR Parcel Team</p>" +
                "</body></html>",
                receiverName, trackingNumber, status, remarks != null ? remarks : "No remarks provided"
            ), true);
            mailSender.send(receiverMessage);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send status update email", e);
        }
    }

    @Override
    public void sendEmail(String to, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, false);
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }
}