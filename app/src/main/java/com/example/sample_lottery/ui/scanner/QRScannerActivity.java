package com.example.sample_lottery.ui.scanner;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.sample_lottery.R;
import com.example.sample_lottery.ui.event.EventDetailActivity;
import com.example.sample_lottery.services.QRCodeService;
import com.google.zxing.Result;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;

public class QRScannerActivity extends AppCompatActivity {
    private static final String TAG = "QRScannerActivity";
    private static final int CAMERA_PERMISSION_REQUEST = 1001;
    
    private DecoratedBarcodeView barcodeView;
    private QRCodeService qrCodeService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);
        
        initializeViews();
        checkCameraPermission();
    }
    
    private void initializeViews() {
        barcodeView = findViewById(R.id.barcodeView);
        qrCodeService = new QRCodeService();
        
        barcodeView.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {
                if (result.getText() != null) {
                    handleQRCodeResult(result.getText());
                }
            }
            
            @Override
            public void possibleResultPoints(java.util.List<com.google.zxing.ResultPoint> resultPoints) {
                // Optional: Handle possible result points
            }
        });
    }
    
    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                    new String[]{Manifest.permission.CAMERA}, 
                    CAMERA_PERMISSION_REQUEST);
        } else {
            startScanning();
        }
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startScanning();
            } else {
                Toast.makeText(this, "Camera permission is required to scan QR codes", 
                        Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }
    
    private void startScanning() {
        barcodeView.resume();
    }
    
    private void handleQRCodeResult(String qrCodeText) {
        Log.d(TAG, "QR Code scanned: " + qrCodeText);
        
        if (qrCodeService.isValidQRCodeUrl(qrCodeText)) {
            // Process the QR code
            qrCodeService.processQRCodeScan(qrCodeText, task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    // Navigate to event detail
                    Intent intent = new Intent(this, EventDetailActivity.class);
                    intent.putExtra("eventId", task.getResult().getId());
                    startActivity(intent);
                    finish();
                } else {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Invalid QR code or event not found", 
                                Toast.LENGTH_LONG).show();
                    });
                }
            });
        } else {
            Toast.makeText(this, "Invalid QR code format", Toast.LENGTH_LONG).show();
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
                == PackageManager.PERMISSION_GRANTED) {
            barcodeView.resume();
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        barcodeView.pause();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        barcodeView.pause();
    }
}


