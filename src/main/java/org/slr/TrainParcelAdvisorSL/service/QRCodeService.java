package org.slr.TrainParcelAdvisorSL.service;

import java.awt.image.BufferedImage;

public interface QRCodeService {
    BufferedImage generateQRCode(String content, int width, int height);
    String generateParcelQRCodeContent(String trackingNumber);
    String generateTicketQRCodeContent(String bookingReference, String travelDate, String passengerNic);
}
