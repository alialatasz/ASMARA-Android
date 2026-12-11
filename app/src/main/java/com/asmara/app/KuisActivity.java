package com.asmara.app;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;

import java.util.ArrayList;
import java.util.List;

public class KuisActivity extends AppCompatActivity {

    private List<Soal> soalList;
    private int currentSoalIndex = 0;
    
    // State Tracking
    private int[] jawabanUser; // -1 if not answered
    private boolean[] isTimeout; // true if time ran out
    
    private TextView tvProgress, tvPertanyaan, tvTimer;
    private ProgressBar pbKuis;
    private ImageView ivKuisImage;
    private MaterialButton btnOpsiA, btnOpsiB, btnOpsiC;
    private MaterialButton btnPrev, btnNext;
    private MaterialButton btnDragDropLaunch;

    private CountDownTimer countDownTimer;
    private long timeLeftInMillis = 40000; // 40 detik per soal
    private final long TIMER_DURATION = 40000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kuis);

        tvProgress = findViewById(R.id.tv_progress);
        tvPertanyaan = findViewById(R.id.tv_pertanyaan);
        tvTimer = findViewById(R.id.tv_timer);
        pbKuis = findViewById(R.id.pb_kuis);
        ivKuisImage = findViewById(R.id.iv_kuis_image);
        btnOpsiA = findViewById(R.id.btn_opsi_a);
        btnOpsiB = findViewById(R.id.btn_opsi_b);
        btnOpsiC = findViewById(R.id.btn_opsi_c);
        btnPrev = findViewById(R.id.btn_prev);
        btnNext = findViewById(R.id.btn_next);
        btnDragDropLaunch = findViewById(R.id.btn_dragdrop_launch);

        btnDragDropLaunch.setOnClickListener(v -> {
            Intent intent = new Intent(this, DragDropActivity.class);
            startActivityForResult(intent, 1500);
        });

        FloatingActionButton btnBack = findViewById(R.id.btn_back_kuis);
        btnBack.setOnClickListener(v -> finish());

        loadDataSoal();
        pbKuis.setMax(soalList.size());
        
        jawabanUser = new int[soalList.size()];
        isTimeout = new boolean[soalList.size()];
        for(int i=0; i<soalList.size(); i++) {
            jawabanUser[i] = -1;
            isTimeout[i] = false;
        }

        tampilkanSoal();

        btnOpsiA.setOnClickListener(v -> animateButtonAndCheck(v, 0));
        btnOpsiB.setOnClickListener(v -> animateButtonAndCheck(v, 1));
        btnOpsiC.setOnClickListener(v -> animateButtonAndCheck(v, 2));
        
        btnPrev.setOnClickListener(v -> {
            if (currentSoalIndex > 0) {
                currentSoalIndex--;
                tampilkanSoal();
            }
        });
        
        btnNext.setOnClickListener(v -> {
            if (currentSoalIndex < soalList.size() - 1) {
                currentSoalIndex++;
                tampilkanSoal();
            } else {
                selesaiKuis();
            }
        });
    }

    private void animateButtonAndCheck(View view, int indeksPilihan) {
        if (jawabanUser[currentSoalIndex] != -1) return; 
        if (countDownTimer != null) countDownTimer.cancel();
        kunciPilihan(true);
        
        view.animate()
                .scaleX(0.95f).scaleY(0.95f)
                .setDuration(100)
                .withEndAction(() -> {
                    view.animate()
                            .scaleX(1.05f).scaleY(1.05f)
                            .setDuration(100)
                            .withEndAction(() -> {
                                view.animate()
                                        .scaleX(1.0f).scaleY(1.0f)
                                        .setDuration(100)
                                        .withEndAction(() -> cekJawaban(indeksPilihan))
                                        .start();
                            })
                            .start();
                })
                .start();
    }

    private void loadDataSoal() {
        soalList = SoalRepository.getDaftarSoal();
    }

    private void tampilkanSoal() {
        if (countDownTimer != null) countDownTimer.cancel();

        Soal soal = soalList.get(currentSoalIndex);

        tvProgress.setText("Soal " + (currentSoalIndex + 1) + " dari " + soalList.size());
        pbKuis.setProgress(currentSoalIndex + 1);

        tvPertanyaan.setText(soal.getPertanyaan());
        String[] opsi = soal.getOpsi();
        
        resetButtonVisuals();
        btnOpsiA.setText("A. " + opsi[0]);
        btnOpsiB.setText("B. " + opsi[1]);
        btnOpsiC.setText("C. " + opsi[2]);

        if (soal.getImageName() != null && !soal.getImageName().isEmpty()) {
            ivKuisImage.setVisibility(View.VISIBLE);
            if (soal.getImageName().startsWith("http")) {
                com.bumptech.glide.Glide.with(this)
                    .load(soal.getImageName())
                    .into(ivKuisImage);
            } else {
                int imageRes = getResources().getIdentifier(soal.getImageName(), "drawable", getPackageName());
                if(imageRes != 0) ivKuisImage.setImageResource(imageRes);
            }
        } else {
            ivKuisImage.setVisibility(View.GONE);
        }
        
        // Handle Drag Drop Question Type
        if ("soal_15_dragdrop".equals(soal.getImageName())) {
            btnOpsiA.setVisibility(View.GONE);
            btnOpsiB.setVisibility(View.GONE);
            btnOpsiC.setVisibility(View.GONE);
            btnDragDropLaunch.setVisibility(View.VISIBLE);
        } else {
            btnOpsiA.setVisibility(View.VISIBLE);
            btnOpsiB.setVisibility(View.VISIBLE);
            btnOpsiC.setVisibility(View.VISIBLE);
            btnDragDropLaunch.setVisibility(View.GONE);
        }
        
        btnPrev.setEnabled(currentSoalIndex > 0);
        
        if (currentSoalIndex == soalList.size() - 1) {
            btnNext.setText("SELESAI");
            btnNext.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.success)));
        } else {
            btnNext.setText("SELANJUTNYA →");
            btnNext.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.primary)));
        }

        // Cek apakah soal sudah dijawab
        if (jawabanUser[currentSoalIndex] != -1 || isTimeout[currentSoalIndex]) {
            tvTimer.setText("—");
            tvTimer.setTextColor(getColor(R.color.text_medium));
            kunciPilihan(true);
            tampilkanJawaban(jawabanUser[currentSoalIndex], soal.getJawabanBenar());
        } else {
            timeLeftInMillis = TIMER_DURATION;
            tvTimer.setTextColor(getColor(R.color.accent_orange));
            kunciPilihan(false);
            startTimer();
        }
    }

    private void resetButtonVisuals() {
        MaterialButton[] btns = {btnOpsiA, btnOpsiB, btnOpsiC};
        for(MaterialButton b : btns) {
            b.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.white)));
            b.setStrokeColor(ColorStateList.valueOf(getColor(R.color.primary)));
            b.setTextColor(getColor(R.color.text_dark));
        }
    }

    private void kunciPilihan(boolean kunci) {
        btnOpsiA.setEnabled(!kunci);
        btnOpsiB.setEnabled(!kunci);
        btnOpsiC.setEnabled(!kunci);
    }

    private void tampilkanJawaban(int userAns, int correctAns) {
        MaterialButton[] btns = {btnOpsiA, btnOpsiB, btnOpsiC};
        
        // Highlight correct answer
        btns[correctAns].setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.success)));
        btns[correctAns].setTextColor(getColor(R.color.white));
        
        // Highlight wrong answer if user chose wrong
        if (userAns != -1 && userAns != correctAns) {
            btns[userAns].setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.danger)));
            btns[userAns].setTextColor(getColor(R.color.white));
        }
    }

    private android.media.MediaPlayer feedbackMediaPlayer;

    private void playFeedbackSound(boolean isCorrect) {
        if (feedbackMediaPlayer != null) {
            feedbackMediaPlayer.release();
        }
        feedbackMediaPlayer = android.media.MediaPlayer.create(this, isCorrect ? R.raw.suara_benar : R.raw.suara_salah);
        if (feedbackMediaPlayer != null) {
            feedbackMediaPlayer.setOnCompletionListener(mp -> {
                mp.release();
                feedbackMediaPlayer = null;
            });
            feedbackMediaPlayer.start();
        }
    }

    private void cekJawaban(int indeksPilihan) {
        if (countDownTimer != null) countDownTimer.cancel();
        
        jawabanUser[currentSoalIndex] = indeksPilihan;
        Soal soal = soalList.get(currentSoalIndex);
        
        kunciPilihan(true);
        tampilkanJawaban(indeksPilihan, soal.getJawabanBenar());

        String rawFeedback = soal.getFeedback();
        // Menghapus kata pujian di awal kalimat agar tidak tabrakan saat jawaban salah
        String cleanedFeedback = rawFeedback.replaceAll("^(?i)(Benar!|Tepat!|Hebat!|Betul!|Sempurna!)\\s*", "");

        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        
        boolean isCorrect = (indeksPilihan == soal.getJawabanBenar());
        playFeedbackSound(isCorrect);
        
        if (isCorrect) {
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(new long[]{0, 50, 50, 50}, -1)); // Getar pendek ganda
                } else {
                    vibrator.vibrate(new long[]{0, 50, 50, 50}, -1);
                }
            }
        } else {
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE)); // Getar panjang sekali
                } else {
                    vibrator.vibrate(300);
                }
            }
        }

        // Tampilkan Dialog Penjelasan
        tampilkanDialogFeedback(isCorrect, rawFeedback);
    }
    
    private void tampilkanDialogFeedback(boolean isCorrect, String penjelasan) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_feedback_maskot);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
            int width = (int)(getResources().getDisplayMetrics().widthPixels * 0.90);
            dialog.getWindow().setLayout(width, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextView tvJudul = dialog.findViewById(R.id.tv_judul_feedback);
        TextView tvPenjelasan = dialog.findViewById(R.id.tv_penjelasan_feedback);
        MaterialButton btnLanjut = dialog.findViewById(R.id.btn_lanjut_feedback);
        ImageView imgMaskot = dialog.findViewById(R.id.img_maskot_feedback);

        if (isCorrect) {
            tvJudul.setText("Hebat! Jawabanmu Benar");
            tvJudul.setTextColor(getColor(R.color.success));
            imgMaskot.setImageResource(R.drawable.maskot_asmara); 
        } else {
            tvJudul.setText("Ups! Jawabanmu Kurang Tepat");
            tvJudul.setTextColor(getColor(R.color.danger));
            imgMaskot.setImageResource(R.drawable.maskot_asmara); 
        }
        
        tvPenjelasan.setText(penjelasan);

        btnLanjut.setOnClickListener(v -> {
            dialog.dismiss();
            autoNextUnanswered();
        });
        
        dialog.setCancelable(false);
        dialog.show();
    }
    
    private void autoNextUnanswered() {
        // Cari soal berikutnya yang belum dijawab
        int nextIndex = -1;
        for (int i = 1; i <= soalList.size(); i++) {
            int idx = (currentSoalIndex + i) % soalList.size();
            if (jawabanUser[idx] == -1 && !isTimeout[idx]) {
                nextIndex = idx;
                break;
            }
        }
        
        if (nextIndex != -1) {
            currentSoalIndex = nextIndex;
            tampilkanSoal();
        }
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerUI();
            }
            @Override
            public void onFinish() {
                isTimeout[currentSoalIndex] = true;
                kunciPilihan(true);
                tampilkanJawaban(-1, soalList.get(currentSoalIndex).getJawabanBenar());
                tampilkanDialogFeedback(false, "Waktu kamu sudah habis. " + soalList.get(currentSoalIndex).getFeedback());
            }
        }.start();
    }

    private void updateTimerUI() {
        int seconds = (int) (timeLeftInMillis / 1000);
        tvTimer.setText(seconds + "s");
        if (seconds <= 5) {
            tvTimer.setTextColor(getColor(R.color.danger));
        } else {
            tvTimer.setTextColor(getColor(R.color.accent_orange));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1500 && resultCode == RESULT_OK) {
            // Berhasil susun pintu
            cekJawaban(0); // Pilihan 0 adalah indeks jawaban benar di Soal 15
        }
    }

    private void selesaiKuis() {
        if (countDownTimer != null) countDownTimer.cancel();
        
        int jawabanBenar = 0;
        int jawabanSalah = 0;
        
        for (int i = 0; i < soalList.size(); i++) {
            if (jawabanUser[i] == soalList.get(i).getJawabanBenar()) {
                jawabanBenar++;
            } else if (jawabanUser[i] != -1 || isTimeout[i]) {
                jawabanSalah++;
            }
        }
        
        int score = (int) (((double) jawabanBenar / soalList.size()) * 100);

        Intent intent = new Intent(this, HasilKuisActivity.class);
        intent.putExtra("SKOR", score);
        intent.putExtra("BENAR", jawabanBenar);
        intent.putExtra("SALAH", jawabanSalah);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}

