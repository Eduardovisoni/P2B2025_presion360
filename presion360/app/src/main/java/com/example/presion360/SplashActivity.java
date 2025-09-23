package com.example.presion360;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.VideoView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    private VideoView videoView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        videoView = findViewById(R.id.splashVideo);

        try {
            Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.splashvideo);
            videoView.setVideoURI(videoUri);

            videoView.setOnPreparedListener(mediaPlayer -> {
                mediaPlayer.setVolume(0f, 0f);
                videoView.seekTo(0);
                videoView.start();
            });

            videoView.setOnCompletionListener(mp -> {
                navigateToNextActivity(); // Llamada al nuevo método
            });

            videoView.requestFocus();
            videoView.setZOrderOnTop(true);

        } catch (Exception e) {
            // En caso de error al cargar el video, también decidir a dónde navegar
            navigateToNextActivity(); // Llamada al nuevo método
        }
    }

    private void navigateToNextActivity() {
        // Usar AppPreferences.PREFS_NAME en lugar de LoginActivity.PREFS_NAME
        SharedPreferences sharedPreferences = getSharedPreferences(AppPreferences.PREFS_NAME, Context.MODE_PRIVATE);
        boolean isLoggedIn = sharedPreferences.getBoolean(LoginActivity.IS_LOGGED_IN_KEY, false); // IS_LOGGED_IN_KEY sigue siendo de LoginActivity por ahora

        Intent intent;
        if (isLoggedIn) {
            intent = new Intent(SplashActivity.this, MainNavigationActivity.class);
        } else {
            intent = new Intent(SplashActivity.this, LoginActivity.class);
        }
        startActivity(intent);
        finish(); // Finalizar SplashActivity para que no se pueda volver a ella
    }

    @Override
    protected void onDestroy() {
        if (videoView != null) {
            videoView.stopPlayback();
        }
        super.onDestroy();
    }
}
