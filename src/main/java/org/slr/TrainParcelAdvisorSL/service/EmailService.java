package org.slr.TrainParcelAdvisorSL.service;

import java.awt.image.BufferedImage;

public interface EmailService {
    void sendBookingConfirmation(String trackingNumber, String senderEmail, String receiverEmail,
                                String senderName, String receiverName, String trainNumber,
                                String startingDestination, String destination, double totalCharge,
                                BufferedImage qrCodeImage);

    void sendStatusUpdateNotification(String trackingNumber, String senderEmail, String receiverEmail,
                                    String senderName, String receiverName, String status,
                                    String remarks);

    void sendTicketBookingConfirmation(String bookingReference, String passengerEmail,
                                      String passengerName, String trainNumber,
                                      String originStation, String destinationStation,
                                      String travelDate, double totalFare,
                                      BufferedImage qrCodeImage);

    void sendTicketStatusUpdateNotification(String bookingReference, String passengerEmail,
                                           String passengerName, String status, String remarks);
}
