package org.slrparcelwebbe.service;

import java.awt.image.BufferedImage;

public interface QRCodeService {
    BufferedImage generateQRCode(String content, int width, int height);
    String generateParcelQRCodeContent(String trackingNumber);
} 