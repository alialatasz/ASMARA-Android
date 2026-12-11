package com.asmara.app;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.OvershootInterpolator;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.android.material.button.MaterialButton;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.widget.Button;
import android.widget.TextView;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Fullscreen
        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.activity_splash);

        ConstraintLayout layoutWelcome = findViewById(R.id.layout_welcome);
        View layoutLoading = findViewById(R.id.layout_loading);
        MaterialButton btnMulai = findViewById(R.id.btn_mulai);
        ImageView maskotLoading = findViewById(R.id.iv_maskot_loading);

        // Initial entry animation for Welcome screen
        AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
        fadeIn.setDuration(800);
        layoutWelcome.startAnimation(fadeIn);

        // Request POST_NOTIFICATIONS on Android 13+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        SoalRepository.initFirebaseSoal();

        // Cek Pembaruan OTA (In-App Update)
        DatabaseReference updateRef = FirebaseDatabase.getInstance("https://asmara-44eec-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("app_config");
        updateRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists() && !isFinishing()) {
                    Long latestVersion = snapshot.child("latest_version_code").getValue(Long.class);
                    String url = snapshot.child("download_url").getValue(String.class);
                    int currentVersion = 1;
                    try {
                        currentVersion = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    
                    if (latestVersion != null && latestVersion > currentVersion && url != null) {
                        Dialog dialog = new Dialog(SplashActivity.this);
                        dialog.setContentView(R.layout.dialog_update);
                        dialog.setCancelable(false);
                        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

                        TextView tvTitle = dialog.findViewById(R.id.tv_dialog_title);
                        TextView tvMessage = dialog.findViewById(R.id.tv_dialog_message);
                        Button btnUpdate = dialog.findViewById(R.id.btn_dialog_update);
                        Button btnNanti = dialog.findViewById(R.id.btn_dialog_nanti);

                        tvTitle.setText("Hore! Ada Fitur Baru!");
                        tvMessage.setText("ASMARA versi terbaru (" + latestVersion + ") sudah tersedia. Yuk update agar belajarnya makin seru!");

                        btnUpdate.setOnClickListener(v -> {
                            new UpdateManager(SplashActivity.this).downloadAndInstallUpdate(url, String.valueOf(latestVersion));
                            dialog.dismiss();
                        });

                        btnNanti.setOnClickListener(v -> dialog.dismiss());

                        dialog.show();

                        // Animasi membal (Overshoot) untuk dialog
                        View dialogView = dialog.getWindow().getDecorView();
                        dialogView.setScaleX(0.5f);
                        dialogView.setScaleY(0.5f);
                        dialogView.setAlpha(0f);
                        dialogView.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .alpha(1f)
                                .setDuration(500)
                                .setInterpolator(new OvershootInterpolator(1.5f))
                                .start();
                    }
                }
            }
            @Override
            public void onCancelled(DatabaseError error) {}
        });

        // ------------------ ANIMASI MASKOT WELCOME ------------------
        ImageView ivMaskotFront = findViewById(R.id.iv_maskot_front);
        if (ivMaskotFront != null) {
            // Animasi Idle (Pulse)
            ObjectAnimator scaleDownX = ObjectAnimator.ofFloat(ivMaskotFront, "scaleX", 1.0f, 1.06f);
            ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(ivMaskotFront, "scaleY", 1.0f, 1.06f);
            scaleDownX.setRepeatCount(ValueAnimator.INFINITE);
            scaleDownY.setRepeatCount(ValueAnimator.INFINITE);
            scaleDownX.setRepeatMode(ValueAnimator.REVERSE);
            scaleDownY.setRepeatMode(ValueAnimator.REVERSE);
            scaleDownX.setDuration(1000);
            scaleDownY.setDuration(1000);

            AnimatorSet pulseSet = new AnimatorSet();
            pulseSet.playTogether(scaleDownX, scaleDownY);

            // Animasi Masuk (Pop-up & Bounce)
            ivMaskotFront.setTranslationY(300f);
            ivMaskotFront.setScaleX(0.5f);
            ivMaskotFront.setScaleY(0.5f);
            ivMaskotFront.setAlpha(0f);

            ivMaskotFront.animate()
                    .translationY(0f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(800)
                    .setStartDelay(300)
                    .setInterpolator(new OvershootInterpolator(1.5f))
                    .withEndAction(pulseSet::start)
                    .start();
        }
        // -----------------------------------------------------------

        btnMulai.setOnClickListener(v -> {
            // Disable button to prevent double-clicks
            btnMulai.setEnabled(false);

            // Animasi transisi ke Loading
            AlphaAnimation fadeOut = new AlphaAnimation(1f, 0f);
            fadeOut.setDuration(400);
            fadeOut.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}
                @Override
                public void onAnimationRepeat(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    layoutWelcome.setVisibility(View.GONE);
                    layoutLoading.setVisibility(View.VISIBLE);

                    // Animasi Mascot Welcome membesar dengan efek membal (Overshoot)
                    ScaleAnimation scaleAnim = new ScaleAnimation(
                        0.3f, 1.0f, 0.3f, 1.0f,
                        Animation.RELATIVE_TO_SELF, 0.5f,
                        Animation.RELATIVE_TO_SELF, 0.5f
                    );
                    scaleAnim.setDuration(800);
                    scaleAnim.setInterpolator(new OvershootInterpolator(1.2f));

                    AlphaAnimation fadeInLoading = new AlphaAnimation(0f, 1f);
                    fadeInLoading.setDuration(500);

                    AnimationSet loadingAnim = new AnimationSet(true);
                    loadingAnim.addAnimation(scaleAnim);
                    loadingAnim.addAnimation(fadeInLoading);
                    
                    maskotLoading.startAnimation(loadingAnim);

                    // Pindah ke halaman utama setelah delay animasi
                    new Handler().postDelayed(() -> {
                        // Selalu ke Onboarding (3 slide awal)
                        Intent intent = new Intent(SplashActivity.this, OnboardingActivity.class);
                        startActivity(intent);
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    }, 2500); // 2.5 detik durasi loading
                }
            });
            layoutWelcome.startAnimation(fadeOut);
        });
    }
}
