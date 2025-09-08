package com.example.opticals;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.airbnb.lottie.LottieAnimationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 3500;

    private ImageView logoImage;
    private TextView visionText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        LottieAnimationView animationView = findViewById(R.id.splash_animation_view);
        logoImage = findViewById(R.id.logoImage);
        visionText = findViewById(R.id.visionText);

        // Load animations
        Animation fadeInScale = AnimationUtils.loadAnimation(this, R.anim.fade_in_scale);
        Animation fadeInText = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);

        logoImage.startAnimation(fadeInScale);
        logoImage.animate().alpha(1f).setDuration(1000).start();

        // Show brand text after logo animation
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            visionText.startAnimation(fadeInText);
            visionText.animate().alpha(1f).setDuration(800).start();
        }, 1200);

        // Navigate after splash
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            Intent intent = (user != null) ?
                    new Intent(SplashActivity.this, MainActivity.class) :
                    new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }, SPLASH_DURATION);
    }
}
