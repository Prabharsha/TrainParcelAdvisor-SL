package org.slrparcelwebbe.service.impl;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.slrparcelwebbe.service.QRCodeService;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;

@Service
public class QRCodeServiceImpl implements QRCodeService {
    @Override
    public BufferedImage generateQRCode(String content, int width, int height) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height);
            return MatrixToImageWriter.toBufferedImage(bitMatrix);
        } catch (WriterException e) {
            throw new RuntimeException("Error generating QR code", e);
        }
    }

    @Override
    public String generateParcelQRCodeContent(String trackingNumber) {
        return String.format(
            "SLR Parcel Tracking\n\n" +
            "Tracking Number: %s\n" +
            "Scan this code to view parcel details",
            trackingNumber
        );
    }
} 