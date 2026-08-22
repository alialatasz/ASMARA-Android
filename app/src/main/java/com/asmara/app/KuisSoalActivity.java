package com.asmara.app;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Intent;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import androidx.appcompat.widget.AppCompatButton;

public class KuisSoalActivity extends AppCompatActivity {

    private int nomorSoal;
    private Soal soalSaatIni;
    private QuizSession session;
    
    private TextView tvNomorHeader, tvPertanyaan, tvTimer;
    private ImageView imgSoal;
    private AppCompatButton btnA, btnB, btnC;
    private MaterialButton btnPrev, btnNext;
    private CheckBox cbRaguRagu;
    private LinearLayout containerMultipleChoice;
    private RelativeLayout containerDragDrop;
    
    private CountDownTimer timer;
    private android.media.SoundPool soundPool;
    private int soundBenar, soundSalah;
    private boolean sudahDijawab = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kuis_soal);

        session = QuizSession.getInstance();
        nomorSoal = getIntent().getIntExtra("NOMOR_SOAL", 0);

        // Proteksi: Jika Android membunuh proses di latar belakang,
        // data kuis di memori akan hilang. Arahkan kembali ke grid.
        if (session.daftarSoal == null || session.jawabanSiswa == null) {
            Toast.makeText(this, "Sesi kuis berakhir, silakan mulai ulang.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Inisialisasi SoundPool untuk audio instan pada channel MEDIA (Musik/Video)
        android.media.AudioAttributes audioAttributes = new android.media.AudioAttributes.Builder()
                .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                .build();
        soundPool = new android.media.SoundPool.Builder()
                .setMaxStreams(2)
                .setAudioAttributes(audioAttributes)
                .build();
        soundBenar = soundPool.load(this, R.raw.suara_benar, 1);
        soundSalah = soundPool.load(this, R.raw.suara_salah, 1);

        initViews();
        tampilkanSoal();
    }

    private void initViews() {
        tvNomorHeader = findViewById(R.id.tv_nomor_soal_header);
        tvPertanyaan = findViewById(R.id.tv_pertanyaan_soal);
        tvTimer = findViewById(R.id.tv_timer_soal);
        imgSoal = findViewById(R.id.img_soal);
        
        btnA = findViewById(R.id.btn_opsi_a);
        btnB = findViewById(R.id.btn_opsi_b);
        btnC = findViewById(R.id.btn_opsi_c);
        
        btnPrev = findViewById(R.id.btn_prev_soal);
        btnNext = findViewById(R.id.btn_next_soal);
        cbRaguRagu = findViewById(R.id.cb_ragu_ragu);
        
        containerMultipleChoice = findViewById(R.id.container_multiple_choice);
        containerDragDrop = findViewById(R.id.container_drag_drop);

        findViewById(R.id.btn_back_soal).setOnClickListener(v -> { SoundHelper.playClick(); finishKuis(); });
        
        btnPrev.setOnClickListener(v -> { SoundHelper.playClick(); navigasiSoal(nomorSoal - 1); });
        btnNext.setOnClickListener(v -> { SoundHelper.playClick(); navigasiSoal(nomorSoal + 1); });
        
        cbRaguRagu.setOnCheckedChangeListener((buttonView, isChecked) -> {
            session.raguRagu[nomorSoal] = isChecked;
        });
    }

    private void tampilkanSoal() {
        if (nomorSoal < 0 || nomorSoal >= session.daftarSoal.size()) return;
        
        soalSaatIni = session.daftarSoal.get(nomorSoal);
        sudahDijawab = session.jawabanSiswa[nomorSoal] != -1;
        
        tvNomorHeader.setText("Soal " + (nomorSoal + 1) + "/25");
        tvPertanyaan.setText(soalSaatIni.getPertanyaan());
        cbRaguRagu.setChecked(session.raguRagu[nomorSoal]);

        // Atur Gambar
        if (soalSaatIni.getImageName() != null && !soalSaatIni.getImageName().isEmpty()) {
            int imgRes = getResources().getIdentifier(soalSaatIni.getImageName(), "drawable", getPackageName());
            if (imgRes != 0) {
                imgSoal.setVisibility(View.VISIBLE);
                imgSoal.setImageResource(imgRes);
            } else {
                imgSoal.setVisibility(View.GONE);
            }
        } else {
            imgSoal.setVisibility(View.GONE);
        }

        // Atur Navigasi
        btnPrev.setEnabled(nomorSoal > 0);
        if (nomorSoal == session.daftarSoal.size() - 1) {
            btnNext.setText("Selesai");
            btnNext.setBackgroundColor(Color.parseColor("#E53935"));
        } else {
            btnNext.setText("Selanjutnya");
            btnNext.setBackgroundColor(getColor(R.color.primary));
        }

        // Reset state tombol opsi
        AppCompatButton[] opsiBtns = {btnA, btnB, btnC};
        for (int i = 0; i < 3; i++) {
            opsiBtns[i].setText((char)('A' + i) + ". " + soalSaatIni.getOpsi()[i]);
            opsiBtns[i].setBackgroundResource(R.drawable.bg_glass_24_blue);
            opsiBtns[i].setTextColor(Color.parseColor("#333333"));
            opsiBtns[i].setEnabled(!sudahDijawab);
            
            final int index = i;
            opsiBtns[i].setOnClickListener(v -> prosesJawaban(index, v));
        }

        // Tampilkan jawaban jika sudah pernah dijawab
        if (sudahDijawab) {
            int jawaban = session.jawabanSiswa[nomorSoal];
            if (jawaban >= 0 && jawaban <= 2) {
                if (session.statusBenar[nomorSoal]) {
                    opsiBtns[jawaban].setBackgroundResource(R.drawable.bg_glass_24_green); // Hijau
                    opsiBtns[jawaban].setTextColor(Color.WHITE);
                } else {
                    opsiBtns[jawaban].setBackgroundResource(R.drawable.bg_glass_24_red); // Merah
                    opsiBtns[jawaban].setTextColor(Color.WHITE);
                    opsiBtns[soalSaatIni.getJawabanBenar()].setBackgroundResource(R.drawable.bg_glass_24_green);
                    opsiBtns[soalSaatIni.getJawabanBenar()].setTextColor(Color.WHITE);
                }
            }
            tvTimer.setText("-");
        } else {
            mulaiTimer();
        }

        // Setup Drag & Drop khusus Soal 15
        if (nomorSoal == 14) {
            containerMultipleChoice.setVisibility(View.GONE);
            containerDragDrop.setVisibility(View.VISIBLE);
            setupDragAndDrop();
        } else {
            containerMultipleChoice.setVisibility(View.VISIBLE);
            containerDragDrop.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }

    private void mulaiTimer() {
        if (timer != null) timer.cancel();
        tvTimer.setTextColor(Color.parseColor("#333333"));
        
        timer = new CountDownTimer(40000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int detik = (int) (millisUntilFinished / 1000);
                tvTimer.setText(String.valueOf(detik));
                if (detik <= 10) tvTimer.setTextColor(Color.parseColor("#E53935"));
            }

            @Override
            public void onFinish() {
                tvTimer.setText("0");
                prosesJawaban(-2, null); // -2 berarti waktu habis
            }
        }.start();
    }

    private void prosesJawaban(int indexDipilih, View viewDiklik) {
        if (sudahDijawab) return;
        sudahDijawab = true;
        if (timer != null) timer.cancel();

        boolean benar = (indexDipilih == soalSaatIni.getJawabanBenar());
        session.jawabanSiswa[nomorSoal] = indexDipilih;
        session.statusBenar[nomorSoal] = benar;

        // 1. Animasi Klik
        if (viewDiklik != null) {
            ObjectAnimator scaleDown = ObjectAnimator.ofPropertyValuesHolder(
                    viewDiklik,
                    PropertyValuesHolder.ofFloat("scaleX", 0.9f),
                    PropertyValuesHolder.ofFloat("scaleY", 0.9f));
            scaleDown.setDuration(150);
            scaleDown.setRepeatCount(1);
            scaleDown.setRepeatMode(ObjectAnimator.REVERSE);
            scaleDown.start();
        }

        // Disable tombol
        btnA.setEnabled(false); btnB.setEnabled(false); btnC.setEnabled(false);

        // Warnai jawaban
        if (indexDipilih >= 0) {
            AppCompatButton[] opsiBtns = {btnA, btnB, btnC};
            if (benar) {
                opsiBtns[indexDipilih].setBackgroundResource(R.drawable.bg_glass_24_green);
                opsiBtns[indexDipilih].setTextColor(Color.WHITE);
            } else {
                opsiBtns[indexDipilih].setBackgroundResource(R.drawable.bg_glass_24_red);
                opsiBtns[indexDipilih].setTextColor(Color.WHITE);
                opsiBtns[soalSaatIni.getJawabanBenar()].setBackgroundResource(R.drawable.bg_glass_24_green);
                opsiBtns[soalSaatIni.getJawabanBenar()].setTextColor(Color.WHITE);
            }
        }

        // 2. Play Audio Sementara & Tampilkan Feedback Maskot
        tampilkanFeedback(benar);
    }

    private void tampilkanFeedback(boolean benar) {
        // Mainkan efek suara (benar/salah) menggunakan SoundPool
        if (benar) {
            soundPool.play(soundBenar, 1f, 1f, 0, 0, 1f);
        } else {
            soundPool.play(soundSalah, 1f, 1f, 0, 0, 1f);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_feedback_maskot, null);
        
        TextView tvJudul = dialogView.findViewById(R.id.tv_judul_feedback);
        TextView tvPenj = dialogView.findViewById(R.id.tv_penjelasan_feedback);
        
        if (benar) {
            tvJudul.setText("Hebat! Jawaban Benar!");
            tvJudul.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            tvJudul.setText("Yah, Masih Salah!");
            tvJudul.setTextColor(Color.parseColor("#E53935"));
        }
        tvPenj.setText(soalSaatIni.getFeedback());
        
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        
        MaterialButton btnLanjut = dialogView.findViewById(R.id.btn_lanjut_feedback);
        if (btnLanjut != null) {
            btnLanjut.setOnClickListener(v -> {
                dialog.dismiss();
                navigasiSoal(nomorSoal + 1);
            });
        }
        
        dialog.show();
    }

    private void setupDragAndDrop() {
        containerDragDrop.removeAllViews();
        // Implementasi sederhana Drag and Drop.
        // Karena waktu terbatas, kita simulasi klik 3 tempat secara berurutan.
        TextView info = new TextView(this);
        info.setId(View.generateViewId());
        info.setText("Tekan tombol di bawah untuk menyusun:\nPersegi, Persegi Panjang, dan Segitiga secara otomatis sebagai demonstrasi.");
        info.setTextColor(0xFF333333);
        info.setTextSize(14);
        
        RelativeLayout.LayoutParams infoLp = new RelativeLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        infoLp.setMargins(0, 0, 0, 30);
        info.setLayoutParams(infoLp);
        
        containerDragDrop.addView(info);
        
        MaterialButton btnSusun = new MaterialButton(this);
        btnSusun.setText("Susun Pintu Gedung Papak");
        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.addRule(RelativeLayout.BELOW, info.getId());
        lp.addRule(RelativeLayout.CENTER_HORIZONTAL);
        btnSusun.setLayoutParams(lp);
        
        btnSusun.setOnClickListener(v -> {
            SoundHelper.playClick();
            Intent intent = new Intent(KuisSoalActivity.this, DragDropActivity.class);
            startActivityForResult(intent, 1500);
        });
        
        containerDragDrop.addView(btnSusun);
    }

    private void navigasiSoal(int nomorBaru) {
        if (nomorBaru >= 0 && nomorBaru < session.daftarSoal.size()) {
            Intent intent = new Intent(this, KuisSoalActivity.class);
            intent.putExtra("NOMOR_SOAL", nomorBaru);
            startActivity(intent);
            // Animasi geser
            if (nomorBaru > nomorSoal) {
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            } else {
                overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
            }
            finish();
        } else if (nomorBaru == session.daftarSoal.size()) {
            // Selesai kuis, kembali ke grid untuk submit
            finishKuis();
        }
    }

    private void finishKuis() {
        if (timer != null) timer.cancel();
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1500 && resultCode == RESULT_OK) {
            // Secara logika kuis, ini dianggap benar.
            session.jawabanSiswa[nomorSoal] = 1; // 1 adalah index benar untuk soal 15 di array lama
            session.statusBenar[nomorSoal] = true;
            sudahDijawab = true;
            tampilkanFeedback(true);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishKuis();
    }
}
