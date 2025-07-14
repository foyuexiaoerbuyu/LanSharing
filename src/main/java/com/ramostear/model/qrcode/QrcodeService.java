package com.ramostear.model.qrcode;

public interface QrcodeService {
    String generateQrcode(String content);

    int clearQrCodeImgs();
}