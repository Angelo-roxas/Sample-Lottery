package com.example.sample_lottery.services;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sample_lottery.MainActivity;
import com.example.sample_lottery.R;
import com.example.sample_lottery.models.User;
import com.example.sample_lottery.services.AuthService;

public class WelcomeActivity extends AppCompatActivity {
    private Button signInButton, signUpButton, guestButton;
    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        authService = new AuthService();

        signInButton = findViewById(R.id.signInButton);
        signUpButton = findViewById(R.id.signUpButton);
        guestButton = findViewById(R.id.guestButton);

        signInButton.setOnClickListener(v ->
                startActivity(new Intent(this, SignInActivity.class))
        );

        signUpButton.setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class))
        );

        guestButton.setOnClickListener(v -> {
            guestButton.setEnabled(false);
            guestButton.setText("Signing in as guest...");
            authService.signInAnonymously(new AuthService.AuthCallback() {
                @Override
                public void onSuccess(User user) {
                    startActivity(new Intent(WelcomeActivity.this, MainActivity.class));
                    finish();
                }

                @Override
                public void onFailure(String error) {
                    guestButton.setEnabled(true);
                    guestButton.setText("Continue as Guest");
                }
            });
        });
    }
}
