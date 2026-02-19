package org.slrparcelwebbe.service;

import java.awt.image.BufferedImage;

public interface EmailService {
    void sendBookingConfirmation(String trackingNumber, String senderEmail, String receiverEmail, 
                               String senderName, String receiverName, String trainNumber, 
                               String startingDestination, String destination, double totalCharge,
                               BufferedImage qrCodeImage);

    void sendStatusUpdateNotification(String trackingNumber, String senderEmail, String receiverEmail,
                                    String senderName, String receiverName, String status,
                                    String remarks);

    void sendEmail(String to, String subject, String body);
}