package com.asmara.app;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;

public class KuisGridActivity extends AppCompatActivity {

    private String namaSiswa = "";
    private String kelasSiswa = "";
    private AppCompatButton[] tombolNomor;
    private TextView tvProgress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kuis_grid);

        namaSiswa = getIntent().getStringExtra("NAMA_SISWA");
        kelasSiswa = getIntent().getStringExtra("KELAS_SISWA");
        if (namaSiswa == null) namaSiswa = "Siswa";
        if (kelasSiswa == null) kelasSiswa = "-";

        TextView tvNama = findViewById(R.id.tv_nama_grid);
        TextView tvKelas = findViewById(R.id.tv_kelas_grid);
        tvNama.setText(namaSiswa);
        tvKelas.setText("Kelas " + kelasSiswa);
        tvProgress = findViewById(R.id.tv_progress);

        findViewById(R.id.btn_back_kuis_grid).setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // Inisialisasi QuizSession
        if (QuizSession.getInstance().daftarSoal == null) {
            muatSoal(); // Mengisi daftar soal ke dalam QuizSession
            QuizSession.getInstance().init(QuizSession.getInstance().daftarSoal.size());
            QuizSession.getInstance().namaSiswa = namaSiswa;
            QuizSession.getInstance().kelasSiswa = kelasSiswa;
        }

        bangunGridNomor();

        View btnSelesai = findViewById(R.id.btn_selesai_kuis);
        btnSelesai.setOnClickListener(v -> {
            int belumDijawab = 0;
            for (int j : QuizSession.getInstance().jawabanSiswa) {
                if (j == -1) belumDijawab++;
            }

            if (belumDijawab > 0) {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                View dialogView = getLayoutInflater().inflate(R.layout.dialog_konfirmasi_clay, null);
                
                TextView tvMessage = dialogView.findViewById(R.id.tv_dialog_message);
                tvMessage.setText("Masih ada " + belumDijawab + " soal yang belum dijawab. Lanjutkan?");
                
                builder.setView(dialogView);
                AlertDialog dialog = builder.create();
                if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                
                dialogView.findViewById(R.id.btn_dialog_batal).setOnClickListener(view -> dialog.dismiss());
                dialogView.findViewById(R.id.btn_dialog_lanjut).setOnClickListener(view -> {
                    dialog.dismiss();
                    kirimHasil();
                });
                
                dialog.show();
            } else {
                kirimHasil();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        perbaruiSemuaTombolGrid();
        perbaruiProgress();
    }

    private BlurGlassView[] tombolNomorContainer;
    private TextView[] tombolNomorText;

    private void bangunGridNomor() {
        GridLayout grid = findViewById(R.id.grid_nomor_soal);
        grid.removeAllViews();
        int jumlahSoal = QuizSession.getInstance().daftarSoal.size();
        tombolNomorContainer = new BlurGlassView[jumlahSoal];
        tombolNomorText = new TextView[jumlahSoal];

        for (int i = 0; i < jumlahSoal; i++) {
            final int nomorSoal = i;
            
            // Container Claymorphism
            BlurGlassView container = new BlurGlassView(this);
            container.setGlassColor(Color.parseColor("#00A2FF")); // Default blue
            // setCornerRadius using reflection or custom method? Wait, BlurGlassView only has setGlassColor natively available to change easily.
            // But we can set other attributes via XML. Since we create dynamically, BlurGlassView uses default 24dp which is fine.
            
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = (int) (64 * getResources().getDisplayMetrics().density); // sedikit lebih besar
            params.columnSpec = GridLayout.spec(i % 5, 1f);
            params.rowSpec = GridLayout.spec(i / 5);
            params.setMargins(6, 6, 6, 6);
            container.setLayoutParams(params);
            
            // Text Nomor
            TextView tv = new TextView(this);
            tv.setText(String.valueOf(i + 1));
            tv.setTextSize(18f);
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
            tv.setTextColor(Color.WHITE);
            tv.setGravity(android.view.Gravity.CENTER);
            
            FrameLayout.LayoutParams textParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 
                FrameLayout.LayoutParams.MATCH_PARENT
            );
            tv.setLayoutParams(textParams);
            container.addView(tv);

            container.setOnClickListener(v -> {
                SoundHelper.playClick();
                Intent intent = new Intent(KuisGridActivity.this, KuisSoalActivity.class);
                intent.putExtra("NOMOR_SOAL", nomorSoal);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            });

            tombolNomorContainer[i] = container;
            tombolNomorText[i] = tv;
            grid.addView(container);
        }
        perbaruiSemuaTombolGrid();
    }

    private void perbaruiSemuaTombolGrid() {
        if (tombolNomorContainer == null) return;
        QuizSession session = QuizSession.getInstance();
        
        for (int i = 0; i < tombolNomorContainer.length; i++) {
            BlurGlassView container = tombolNomorContainer[i];
            TextView tv = tombolNomorText[i];
            
            tv.setTextColor(Color.WHITE); // Selalu putih sesuai request (warna default kotak biru, hijau, merah, kuning)
            
            if (session.raguRagu[i]) {
                container.setGlassColor(Color.parseColor("#FFC107")); // Kuning
            } else if (session.jawabanSiswa[i] == -1) {
                container.setGlassColor(Color.parseColor("#00A2FF")); // Biru
            } else if (session.statusBenar[i]) {
                container.setGlassColor(Color.parseColor("#4CAF50")); // Hijau
            } else {
                container.setGlassColor(Color.parseColor("#F44336")); // Merah
            }
        }
    }

    private void perbaruiProgress() {
        int dijawab = 0;
        QuizSession session = QuizSession.getInstance();
        for (int j : session.jawabanSiswa) {
            if (j != -1) dijawab++;
        }
        tvProgress.setText(dijawab + "/" + session.daftarSoal.size() + " Dijawab");
    }

    private void kirimHasil() {
        QuizSession session = QuizSession.getInstance();
        int jumlahBenar = 0;
        int jumlahSalah = 0;
        
        for (int i = 0; i < session.daftarSoal.size(); i++) {
            if (session.jawabanSiswa[i] != -1) { // Hanya hitung yang dijawab
                if (session.statusBenar[i]) jumlahBenar++;
                else jumlahSalah++;
            }
        }
        
        int skor = (int) ((jumlahBenar / (float) session.daftarSoal.size()) * 100);

        Intent intent = new Intent(this, HasilKuisActivity.class);
        intent.putExtra("SKOR", skor);
        intent.putExtra("BENAR", jumlahBenar);
        intent.putExtra("SALAH", jumlahSalah);
        intent.putExtra("TOTAL", session.daftarSoal.size());
        intent.putExtra("NAMA_SISWA", namaSiswa);
        intent.putExtra("KELAS_SISWA", kelasSiswa);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private void muatSoal() {
        QuizSession.getInstance().daftarSoal = SoalRepository.getDaftarSoal();
    }
}
