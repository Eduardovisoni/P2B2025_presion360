package com.example.presion360;

import android.content.Intent;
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
            // Pre-carga el video antes de mostrarlo
            Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.splashvideo);
            videoView.setVideoURI(videoUri);

            // Configuramos el video antes de reproducirlo
            videoView.setOnPreparedListener(mediaPlayer -> {
                mediaPlayer.setVolume(0f, 0f);
                // Aseguramos que el video inicie inmediatamente al estar listo
                videoView.seekTo(0);
                videoView.start();
            });

            videoView.setOnCompletionListener(mp -> {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
                finish();
            });

            // Forzamos la pre-carga del video
            videoView.requestFocus();
            videoView.setZOrderOnTop(true);

        } catch (Exception e) {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        if (videoView != null) {
            videoView.stopPlayback();
        }
        super.onDestroy();
    }
}
