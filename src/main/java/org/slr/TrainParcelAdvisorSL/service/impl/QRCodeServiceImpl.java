package org.slr.TrainParcelAdvisorSL.service.impl;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.slr.TrainParcelAdvisorSL.service.QRCodeService;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.util.Base64;

@Service
public class QRCodeServiceImpl implements QRCodeService {

    @Override
    public BufferedImage generateQRCode(String content, int width, int height) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height);
            return MatrixToImageWriter.toBufferedImage(bitMatrix);
        } catch (WriterException e) {
            throw new RuntimeException("Failed to generate QR code", e);
        }
    }

    @Override
    public String generateParcelQRCodeContent(String trackingNumber) {
        return "TrainParcelAdvisorSL Tracking | " + trackingNumber;
    }

    @Override
    public String generateTicketQRCodeContent(String bookingReference, String travelDate, String passengerNic) {
        String rawContent = bookingReference + "|" + travelDate + "|" + passengerNic;
        String encoded = Base64.getEncoder().encodeToString(rawContent.getBytes());
        return "TPA-TICKET|" + encoded;
    }
}
