package com.acural.acurestro.UI;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.acural.acurestro.MainActivity;
import com.acural.acurestro.R;
import com.acural.acurestro.utils.SharedPreManager;

public class SplashScreenActivity extends AppCompatActivity {

    private VideoView videoView;
    private SharedPreManager sharedPreManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash_screen);

        // Apply window insets (lightweight)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        sharedPreManager = new SharedPreManager(this);
        // ✅ Video load SHOULD NOT be placed inside insets listener
        videoView = findViewById(R.id.splashView);

        String videoPath = "android.resource://" + getPackageName() + "/" + R.raw.gif_restro;
        Uri uri = Uri.parse(videoPath);

        videoView.setVideoURI(uri);
        videoView.start();

        videoView.setOnCompletionListener(mp -> {
            Intent i = new Intent(SplashScreenActivity.this, MainActivity.class);
            startActivity(i);
            finish();
            sharedPreManager.setBoolean("tableBookingFirst", false);
        });
    }
}
