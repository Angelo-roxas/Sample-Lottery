package com.example.sample_lottery.services;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.util.Log;

import com.example.sample_lottery.models.QRCodeData;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.util.Date;

public class QRCodeService {
    private static final String TAG = "QRCodeService";
    private DatabaseService databaseService;
    
    public QRCodeService() {
        databaseService = new DatabaseService();
    }
    
    public interface QRCodeCallback {
        void onSuccess(QRCodeData qrCodeData, Bitmap qrCodeBitmap);
        void onFailure(String error);
    }
    
    public void generateQRCodeForEvent(String eventId, QRCodeCallback callback) {
        String qrCodeId = "qr_" + eventId + "_" + System.currentTimeMillis();
        String qrCodeUrl = "lottery://event/" + eventId;
        
        QRCodeData qrCodeData = new QRCodeData(eventId, qrCodeId, qrCodeUrl);
        
        // Generate QR code bitmap
        Bitmap qrCodeBitmap = generateQRCodeBitmap(qrCodeUrl);
        
        if (qrCodeBitmap != null) {
            // Save QR code data to database
            databaseService.createQRCode(qrCodeData, task -> {
                if (task.isSuccessful()) {
                    Log.d(TAG, "QR code created successfully for event: " + eventId);
                    callback.onSuccess(qrCodeData, qrCodeBitmap);
                } else {
                    Log.e(TAG, "Failed to save QR code data", task.getException());
                    callback.onFailure("Failed to save QR code data");
                }
            });
        } else {
            callback.onFailure("Failed to generate QR code bitmap");
        }
    }
    
    public void getQRCodeForEvent(String eventId, OnCompleteListener<QuerySnapshot> listener) {
        databaseService.getQRCodeByEventId(eventId, listener);
    }
    
    public void processQRCodeScan(String qrCodeUrl, OnCompleteListener<DocumentSnapshot> listener) {
        // Extract event ID from QR code URL
        String eventId = extractEventIdFromUrl(qrCodeUrl);
        
        if (eventId != null) {
            // Update scan count
            databaseService.getQRCodeByEventId(eventId, task -> {
                if (task.isSuccessful() && !task.getResult().isEmpty()) {
                    DocumentSnapshot qrCodeDoc = task.getResult().getDocuments().get(0);
                    String qrCodeId = qrCodeDoc.getId();
                    databaseService.updateQRCodeScanCount(qrCodeId, task1 -> {
                        // Get event details
                        databaseService.getEvent(eventId, listener);
                    });
                } else {
                    listener.onComplete(null);
                }
            });
        } else {
            // Invalid QR code URL
            listener.onComplete(null);
        }
    }
    
    private Bitmap generateQRCodeBitmap(String content) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, 512, 512);
            
            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            
            return bitmap;
        } catch (WriterException e) {
            Log.e(TAG, "Error generating QR code", e);
            return null;
        }
    }
    
    private String extractEventIdFromUrl(String qrCodeUrl) {
        try {
            if (qrCodeUrl.startsWith("lottery://event/")) {
                return qrCodeUrl.substring("lottery://event/".length());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error extracting event ID from URL", e);
        }
        return null;
    }
    
    public boolean isValidQRCodeUrl(String qrCodeUrl) {
        return qrCodeUrl != null && qrCodeUrl.startsWith("lottery://event/");
    }
}
