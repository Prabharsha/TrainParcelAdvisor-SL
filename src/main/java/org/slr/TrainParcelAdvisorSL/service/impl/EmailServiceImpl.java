package org.slr.TrainParcelAdvisorSL.service.impl;

import org.slr.TrainParcelAdvisorSL.service.EmailService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;

@Service
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    private byte[] toBytes(BufferedImage image) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert QR code image to bytes", e);
        }
    }

    @Override
    public void sendBookingConfirmation(String trackingNumber, String senderEmail, String receiverEmail,
                                       String senderName, String receiverName, String trainNumber,
                                       String startingDestination, String destination, double totalCharge,
                                       BufferedImage qrCodeImage) {
        try {
            byte[] qrBytes = toBytes(qrCodeImage);

            // Email to sender
            MimeMessage senderMessage = mailSender.createMimeMessage();
            MimeMessageHelper senderHelper = new MimeMessageHelper(senderMessage, true, "UTF-8");
            senderHelper.setTo(senderEmail);
            senderHelper.setSubject("TrainParcelAdvisorSL - Parcel Booking Confirmation");
            senderHelper.setText(String.format(
                    "<html><body>" +
                            "<h2>Dear %s,</h2>" +
                            "<p>Your parcel booking has been confirmed!</p>" +
                            "<p><strong>Tracking Number:</strong> %s</p>" +
                            "<p><strong>Train:</strong> %s</p>" +
                            "<p><strong>From:</strong> %s</p>" +
                            "<p><strong>To:</strong> %s</p>" +
                            "<p><strong>Total Charge:</strong> LKR %.2f</p>" +
                            "<p>Scan the QR code below to view your parcel details:</p>" +
                            "<img src='cid:qrcode' alt='QR Code' style='display:block; margin:20px auto; width:200px; height:200px;'/>" +
                            "<p>Thank you for choosing TrainParcelAdvisorSL!</p>" +
                            "<p>Best regards,<br>TrainParcelAdvisorSL Team</p>" +
                            "</body></html>",
                    senderName, trackingNumber, trainNumber, startingDestination, destination, totalCharge
            ), true);
            senderHelper.addInline("qrcode", new ByteArrayResource(qrBytes), "image/png");
            mailSender.send(senderMessage);

            // Email to receiver
            MimeMessage receiverMessage = mailSender.createMimeMessage();
            MimeMessageHelper receiverHelper = new MimeMessageHelper(receiverMessage, true, "UTF-8");
            receiverHelper.setTo(receiverEmail);
            receiverHelper.setSubject("TrainParcelAdvisorSL - Parcel Delivery Notification");
            receiverHelper.setText(String.format(
                    "<html><body>" +
                            "<h2>Dear %s,</h2>" +
                            "<p>A parcel has been booked for delivery to you!</p>" +
                            "<p><strong>Tracking Number:</strong> %s</p>" +
                            "<p><strong>From:</strong> %s</p>" +
                            "<p>Scan the QR code below to view the parcel details:</p>" +
                            "<img src='cid:qrcode' alt='QR Code' style='display:block; margin:20px auto; width:200px; height:200px;'/>" +
                            "<p>Please be ready to receive the parcel.</p>" +
                            "<p>Best regards,<br>TrainParcelAdvisorSL Team</p>" +
                            "</body></html>",
                    receiverName, trackingNumber, senderName
            ), true);
            receiverHelper.addInline("qrcode", new ByteArrayResource(qrBytes), "image/png");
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
            MimeMessage senderMessage = mailSender.createMimeMessage();
            MimeMessageHelper senderHelper = new MimeMessageHelper(senderMessage, true, "UTF-8");
            senderHelper.setTo(senderEmail);
            senderHelper.setSubject("TrainParcelAdvisorSL - Parcel Status Update");
            senderHelper.setText(String.format(
                    "<html><body>" +
                            "<h2>Dear %s,</h2>" +
                            "<p>Your parcel status has been updated!</p>" +
                            "<p><strong>Tracking Number:</strong> %s</p>" +
                            "<p><strong>New Status:</strong> %s</p>" +
                            "<p><strong>Remarks:</strong> %s</p>" +
                            "<p>Thank you for choosing TrainParcelAdvisorSL!</p>" +
                            "<p>Best regards,<br>TrainParcelAdvisorSL Team</p>" +
                            "</body></html>",
                    senderName, trackingNumber, status, remarks != null ? remarks : "No remarks provided"
            ), true);
            mailSender.send(senderMessage);

            MimeMessage receiverMessage = mailSender.createMimeMessage();
            MimeMessageHelper receiverHelper = new MimeMessageHelper(receiverMessage, true, "UTF-8");
            receiverHelper.setTo(receiverEmail);
            receiverHelper.setSubject("TrainParcelAdvisorSL - Parcel Status Update");
            receiverHelper.setText(String.format(
                    "<html><body>" +
                            "<h2>Dear %s,</h2>" +
                            "<p>The status of your incoming parcel has been updated!</p>" +
                            "<p><strong>Tracking Number:</strong> %s</p>" +
                            "<p><strong>New Status:</strong> %s</p>" +
                            "<p><strong>Remarks:</strong> %s</p>" +
                            "<p>Please be ready to receive the parcel.</p>" +
                            "<p>Best regards,<br>TrainParcelAdvisorSL Team</p>" +
                            "</body></html>",
                    receiverName, trackingNumber, status, remarks != null ? remarks : "No remarks provided"
            ), true);
            mailSender.send(receiverMessage);

        } catch (Exception e) {
            throw new RuntimeException("Failed to send status update email", e);
        }
    }

    @Override
    public void sendTicketBookingConfirmation(String bookingReference, String passengerEmail,
                                              String passengerName, String trainNumber,
                                              String originStation, String destinationStation,
                                              String travelDate, double totalFare,
                                              BufferedImage qrCodeImage) {
        try {
            byte[] qrBytes = toBytes(qrCodeImage);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(passengerEmail);
            helper.setSubject("TrainParcelAdvisorSL - Ticket Booking Confirmation");
            helper.setText(String.format(
                    "<html><body>" +
                            "<h2>Dear %s,</h2>" +
                            "<p>Your train ticket has been confirmed!</p>" +
                            "<p><strong>Booking Reference:</strong> %s</p>" +
                            "<p><strong>Train:</strong> %s</p>" +
                            "<p><strong>From:</strong> %s</p>" +
                            "<p><strong>To:</strong> %s</p>" +
                            "<p><strong>Travel Date:</strong> %s</p>" +
                            "<p><strong>Total Fare:</strong> LKR %.2f</p>" +
                            "<p>Scan the QR code below at the station:</p>" +
                            "<img src='cid:qrcode' alt='QR Code' style='display:block; margin:20px auto; width:200px; height:200px;'/>" +
                            "<p>Thank you for choosing TrainParcelAdvisorSL!</p>" +
                            "<p>Best regards,<br>TrainParcelAdvisorSL Team</p>" +
                            "</body></html>",
                    passengerName, bookingReference, trainNumber, originStation,
                    destinationStation, travelDate, totalFare
            ), true);
            helper.addInline("qrcode", new ByteArrayResource(qrBytes), "image/png");
            mailSender.send(message);

        } catch (Exception e) {
            throw new RuntimeException("Failed to send ticket booking confirmation email", e);
        }
    }

    @Override
    public void sendTicketStatusUpdateNotification(String bookingReference, String passengerEmail,
                                                   String passengerName, String status, String remarks) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(passengerEmail);
            helper.setSubject("TrainParcelAdvisorSL - Ticket Status Update");
            helper.setText(String.format(
                    "<html><body>" +
                            "<h2>Dear %s,</h2>" +
                            "<p>Your ticket booking status has been updated!</p>" +
                            "<p><strong>Booking Reference:</strong> %s</p>" +
                            "<p><strong>New Status:</strong> %s</p>" +
                            "<p><strong>Remarks:</strong> %s</p>" +
                            "<p>Best regards,<br>TrainParcelAdvisorSL Team</p>" +
                            "</body></html>",
                    passengerName, bookingReference, status,
                    remarks != null ? remarks : "No remarks provided"
            ), true);
            mailSender.send(message);

        } catch (Exception e) {
            throw new RuntimeException("Failed to send ticket status update email", e);
        }
    }
}
