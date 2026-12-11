package com.asmara.app;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class MateriDetailActivity extends AppCompatActivity {

    private View layoutPengertian, layoutCiriciri, layoutJaring;
    private LinearLayout tabPengertian, tabCiriciri, tabJaring;
    private ImageView icTabPengertian, icTabCiriciri, icTabJaring;
    private TextView tvTabPengertian, tvTabCiriciri, tvTabJaring;
    
    private TextView tvTitle, badgePengertian, tvContentPengertian, badgeCiriciri, tvContentCiriciri, badgeJaring, tvContentJaring, tvContentJaring2, tvContentJaring3;
    private ImageView ivContentPengertian, ivContentCiriciri, ivContentJaring, ivContentJaring2, ivContentJaring3;
    private View cardJaring2, cardJaring3;
    
    private android.media.MediaPlayer mediaPlayer;
    private com.asmara.app.BlurGlassView btnPlayAudio;
    private ImageView ivAudioIcon;
    private TextView tvAudioText;
    private com.asmara.app.BlurGlassView btnLihat3d;
    
    private String currentShape = "balok";
    private String currentTabName = "pengertian";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_materi_detail);

        ImageView btnBack = findViewById(R.id.btn_back_detail);
        if (btnBack != null) btnBack.setOnClickListener(v -> {
            SoundHelper.playClick();
            onBackPressed();
        });

        // Initialize Views
        tvTitle = findViewById(R.id.tv_materi_title);
        
        layoutPengertian = findViewById(R.id.layout_pengertian);
        layoutCiriciri = findViewById(R.id.layout_ciriciri);
        layoutJaring = findViewById(R.id.layout_jaring);
        
        tabPengertian = findViewById(R.id.tab_pengertian);
        tabCiriciri = findViewById(R.id.tab_ciriciri);
        tabJaring = findViewById(R.id.tab_jaring);
        
        icTabPengertian = findViewById(R.id.ic_tab_pengertian);
        icTabCiriciri = findViewById(R.id.ic_tab_ciriciri);
        icTabJaring = findViewById(R.id.ic_tab_jaring);
        
        tvTabPengertian = findViewById(R.id.tv_tab_pengertian);
        tvTabCiriciri = findViewById(R.id.tv_tab_ciriciri);
        tvTabJaring = findViewById(R.id.tv_tab_jaring);

        // Content Views
        badgePengertian = findViewById(R.id.badge_pengertian);
        tvContentPengertian = findViewById(R.id.tv_content_pengertian);
        ivContentPengertian = findViewById(R.id.iv_content_pengertian);
        
        badgeCiriciri = findViewById(R.id.badge_ciriciri);
        tvContentCiriciri = findViewById(R.id.tv_content_ciriciri);
        ivContentCiriciri = findViewById(R.id.iv_content_ciriciri);
        
        badgeJaring = findViewById(R.id.badge_jaring);
        tvContentJaring = findViewById(R.id.tv_content_jaring);
        ivContentJaring = findViewById(R.id.iv_content_jaring);
        tvContentJaring2 = findViewById(R.id.tv_content_jaring_2);
        ivContentJaring2 = findViewById(R.id.iv_content_jaring_2);
        tvContentJaring3 = findViewById(R.id.tv_content_jaring_3);
        ivContentJaring3 = findViewById(R.id.iv_content_jaring_3);
        cardJaring2 = findViewById(R.id.card_jaring_2);
        cardJaring3 = findViewById(R.id.card_jaring_3);
        
        btnPlayAudio = findViewById(R.id.btn_play_audio);
        ivAudioIcon = findViewById(R.id.iv_audio_icon);
        tvAudioText = findViewById(R.id.tv_audio_text);
        btnLihat3d = findViewById(R.id.btn_lihat_3d);
        
        if (btnPlayAudio != null) {
            btnPlayAudio.setOnClickListener(v -> { SoundHelper.playClick(); toggleAudio(); });
        }
        
        if (btnLihat3d != null) {
            btnLihat3d.setOnClickListener(v -> { SoundHelper.playClick(); bukaViewer3D(); });
        }

        // Get Intent Data
        String materiType = getIntent().getStringExtra("MATERI_TYPE");
        if (materiType == null) materiType = "Balok";
        
        setupContent(materiType);

        // Tab Listeners
        tabPengertian.setOnClickListener(v -> { SoundHelper.playClick(); switchTab(0); });
        tabCiriciri.setOnClickListener(v -> { SoundHelper.playClick(); switchTab(1); });
        tabJaring.setOnClickListener(v -> { SoundHelper.playClick(); switchTab(2); });

        // Default open
        switchTab(0);
    }

    private void setupContent(String type) {
        String t = type.toLowerCase();
        currentShape = t;
        
        // Sembunyikan view ekstra secara default
        if (cardJaring2 != null) cardJaring2.setVisibility(View.GONE);
        if (cardJaring3 != null) cardJaring3.setVisibility(View.GONE);
        tvContentJaring2.setVisibility(View.GONE);
        ivContentJaring2.setVisibility(View.GONE);
        tvContentJaring3.setVisibility(View.GONE);
        ivContentJaring3.setVisibility(View.GONE);
        ivContentJaring.setVisibility(View.VISIBLE);
        tvTabJaring.setText("Jaring-jaring");
        
        if (t.equals("kubus")) {
            tvTitle.setText("Materi Kubus");
            badgePengertian.setText("Pengertian Kubus");
            IconTextHelper.setContextualIcons(this, tvContentPengertian, "Kubus adalah salah satu bangun ruang sisi datar.\n\nKubus mempunyai:\n[SQUARE] 6 sisi berbentuk persegi\n[CHECK] 8 titik sudut\n[CHECK] 12 rusuk yang sama panjang\n\nKubus tersusun dari 6 persegi, lho.");
            ivContentPengertian.setImageResource(R.drawable.ic_kubus); // Placeholder
            
            badgeCiriciri.setText("Ayo Mengenal Persegi");
            IconTextHelper.setContextualIcons(this, tvContentCiriciri, "Jadi, semua bagian kubus berbentuk persegi. Persegi adalah bangun datar.\n\nCiri-ciri Persegi:\n[CHECK] Persegi mempunyai 4 sisi.\n[CHECK] Semua sisinya sama panjang.\n[CHECK] Persegi mempunyai 4 titik sudut.\n[CHECK] Semua sudutnya berbentuk siku-siku.\n\n[INFO] Ingat!\nSemua sisi persegi memiliki panjang yang sama.");
            ivContentCiriciri.setImageResource(R.drawable.img_persegi);
            ivContentCiriciri.setVisibility(View.VISIBLE);
            
            badgeJaring.setText("Jaring-jaring Kubus");
            tvContentJaring.setText("Jaring-jaring kubus adalah kubus yang dibuka dan diratakan menjadi bidang datar.");
            ivContentJaring.setImageResource(R.drawable.jaring_kubus); // Menggunakan jaring kubus asli
            
        } else if (t.equals("balok")) {
            tvTitle.setText("Materi Balok");
            badgePengertian.setText("Pengertian Balok");
            IconTextHelper.setContextualIcons(this, tvContentPengertian, "Balok adalah salah satu bangun ruang sisi datar.\n\nBalok mempunyai:\n[RECTANGLE] 6 sisi berbentuk persegi panjang\n[CHECK] 8 titik sudut\n[CHECK] 12 rusuk\n\nBalok tersusun dari 6 persegi panjang, lho.");
            ivContentPengertian.setImageResource(R.drawable.ic_balok); // Placeholder
            
            badgeCiriciri.setText("Ayo Mengenal Persegi Panjang");
            IconTextHelper.setContextualIcons(this, tvContentCiriciri, "Jadi, semua bagian balok berbentuk persegi panjang.\n\nCiri-ciri Persegi Panjang:\n[CHECK] Persegi panjang mempunyai 4 sisi.\n[CHECK] Persegi panjang mempunyai 4 titik sudut.\n[CHECK] Semua sudutnya berbentuk siku-siku.\n[CHECK] Ada 2 sisi panjang.\n[CHECK] Ada 2 sisi pendek.\n\n[INFO] Ingat!\nSisi yang berhadapan memiliki panjang yang sama.");
            ivContentCiriciri.setImageResource(R.drawable.img_persegipanjang);
            ivContentCiriciri.setVisibility(View.VISIBLE);
            
            badgeJaring.setText("Jaring-jaring Balok");
            tvContentJaring.setText("Jaring-jaring balok adalah balok yang dibuka dan diratakan menjadi bidang datar.");
            ivContentJaring.setImageResource(R.drawable.jaring_balok); // Menggunakan jaring balok asli
            
        } else if (t.equals("limas") || t.equals("limas segiempat")) {
            tvTitle.setText("Materi Limas Segiempat");
            badgePengertian.setText("Pengertian Limas Segiempat");
            IconTextHelper.setContextualIcons(this, tvContentPengertian, "Limas segiempat adalah salah satu bangun ruang sisi datar.\n\nLimas segiempat mempunyai:\n[CHECK] 5 sisi\n[CHECK] 5 titik sudut\n[CHECK] 8 rusuk\n\nSisi limas terdiri dari:\n[SQUARE] 1 sisi berbentuk persegi (alas)\n[TRIANGLE] 4 sisi berbentuk segitiga (sisi tegak)\n\nLimas tersusun dari Persegi dan Segitiga, lho.");
            ivContentPengertian.setImageResource(R.drawable.ic_limas); // Placeholder
            
            badgeCiriciri.setText("Ayo Mengenal Segitiga");
            IconTextHelper.setContextualIcons(this, tvContentCiriciri, "Kamu sudah mengenal persegi, mari mengenal segitiga. Segitiga adalah salah satu bangun datar.\n\nCiri-ciri Segitiga:\n[CHECK] Segitiga mempunyai 3 sisi.\n[CHECK] Segitiga mempunyai 3 titik sudut.\n\n[INFO] Ingat!\nSegitiga selalu memiliki 3 sisi dan 3 titik sudut.");
            ivContentCiriciri.setImageResource(R.drawable.img_segitiga);
            ivContentCiriciri.setVisibility(View.VISIBLE);
            
            badgeJaring.setText("Jaring-jaring Limas");
            tvContentJaring.setText("Jaring-jaring limas segiempat adalah limas segiempat yang dibuka dan diratakan menjadi bidang datar.");
            ivContentJaring.setImageResource(R.drawable.jaring_limas); // Menggunakan jaring limas asli
            
        } else if (t.equals("gedung") || t.equals("gedung papak")) {
            tvTitle.setText("Materi Gedung Papak");
            badgePengertian.setText("Tentang Gedung Papak");
            tvContentPengertian.setText("Gedung Papak adalah bangunan bersejarah di Kota Salatiga yang dibangun pada masa kolonial Belanda sekitar abad ke-19.\n\nKini Gedung Papak difungsikan sebagai Kantor Wali Kota Salatiga dan menjadi warisan sejarah yang dilindungi.");
            ivContentPengertian.setImageResource(R.drawable.ic_collection); // Placeholder
            
            badgeCiriciri.setText("Ciri Khas Bangunan");
            IconTextHelper.setContextualIcons(this, tvContentCiriciri, "Gedung Papak memiliki ciri khas gaya arsitektur Kolonial Belanda.\n\nKarakteristik Utama:\n[CHECK] Didominasi cat warna putih\n[CHECK] Memiliki pilar penyangga berbentuk Balok\n[CHECK] Atap utama mengerucut berbentuk Limas\n[CHECK] Pondasi tiang berbentuk Kubus");
            
            tvTabJaring.setText("Komponen");
            badgeJaring.setText("Struktur Bangun Ruang");
            tvContentJaring.setText("Gedung Papak bukanlah satu bangun ruang tunggal, melainkan gabungan dari berbagai macam bangun ruang sisi datar.\n\n1. Atap Gedung (Limas Segiempat)\nBagian atap Gedung Papak mengerucut ke atas. Jika atap ini dibongkar, ia akan membentuk jaring-jaring Limas Segiempat (1 alas persegi, 4 sisi segitiga).");
            setOptimizedImage(R.drawable.jaring_limas, ivContentJaring);
            
            if (cardJaring2 != null) cardJaring2.setVisibility(View.VISIBLE);
            tvContentJaring2.setVisibility(View.VISIBLE);
            tvContentJaring2.setText("2. Pilar / Tiang Penyangga (Balok)\nBagian tiang-tiang penyangga gedung berbentuk memanjang. Jika tiang penyangga ini dibongkar, ia akan membentuk jaring-jaring Balok (4 sisi persegi panjang, 2 sisi persegi sebagai alas dan tutup).");
            ivContentJaring2.setVisibility(View.VISIBLE);
            setOptimizedImage(R.drawable.jaring_balok, ivContentJaring2);
            
            if (cardJaring3 != null) cardJaring3.setVisibility(View.VISIBLE);
            tvContentJaring3.setVisibility(View.VISIBLE);
            tvContentJaring3.setText("3. Pondasi Dasar Tiang (Kubus)\nDi bagian paling bawah setiap tiang, terdapat pondasi batu bata berbentuk kotak sempurna. Jika pondasi ini dibongkar, ia akan membentuk jaring-jaring Kubus (6 sisi persegi yang sama persis).");
            ivContentJaring3.setVisibility(View.VISIBLE);
            setOptimizedImage(R.drawable.jaring_kubus, ivContentJaring3);
            
            if (btnLihat3d != null) btnLihat3d.setVisibility(View.VISIBLE);
            
        } else if (t.equals("bangun datar") || t.equals("bangundatar")) {
            tvTitle.setText("Materi Bangun Datar");
            badgePengertian.setText("Pengertian Bangun Datar");
            tvContentPengertian.setText("Bangun datar adalah sebuah bangun berupa bidang datar dua dimensi (2D) yang dibatasi oleh garis lurus atau garis lengkung.\n\nBangun datar hanya memiliki panjang dan lebar, tetapi TIDAK memiliki ruang/ketebalan.");
            setOptimizedImage(R.drawable.ic_bangundatar, ivContentPengertian);
            
            badgeCiriciri.setText("Karakteristik Bangun Datar");
            IconTextHelper.setContextualIcons(this, tvContentCiriciri, "Ada 3 bangun datar utama yang sering kita jumpai:\n\n[NUM1] Persegi\n[CHECK] Memiliki 4 buah sisi sama panjang.\n[CHECK] Memiliki 4 buah titik sudut siku-siku.\n\n[NUM2] Persegi Panjang\n[CHECK] Memiliki 2 pasang sisi sejajar.\n[CHECK] Memiliki 4 buah titik sudut siku-siku.\n\n[NUM3] Segitiga\n[CHECK] Memiliki 3 buah sisi.\n[CHECK] Memiliki 3 buah titik sudut.");
            
            tvTabJaring.setText("Penerapan");
            badgeJaring.setText("Penerapan di Gedung Papak");
            tvContentJaring.setText("Bentuk bangun datar sangat banyak diaplikasikan pada desain arsitektur Gedung Papak. Coba perhatikan baik-baik:\n\n1. Pintu Utama (Persegi Panjang & Segitiga)\nBagian daun pintu berbentuk persegi panjang yang memanjang ke atas. Sedangkan di bagian atas pintu biasanya terdapat ornamen tambahan atau lubang angin berbentuk segitiga.");
            setOptimizedImage(R.drawable.img_papak, ivContentJaring);
            
            cardJaring2.setVisibility(View.VISIBLE);
            tvContentJaring2.setVisibility(View.VISIBLE);
            tvContentJaring2.setText("2. Jendela Gedung (Persegi Panjang)\nJendela-jendela bergaya kolonial Belanda di Gedung Papak dirancang memanjang ke atas sehingga membentuk bangun datar persegi panjang.");
            ivContentJaring2.setVisibility(View.VISIBLE);
            setOptimizedImage(R.drawable.soal_14, ivContentJaring2);
            
            cardJaring3.setVisibility(View.VISIBLE);
            tvContentJaring3.setVisibility(View.VISIBLE);
            tvContentJaring3.setText("3. Atap Depan Papak (Persegi Panjang)\nGedung ini disebut 'Papak' karena memiliki struktur bidang datar di bagian depan atasnya. Jika kita perhatikan dari arah depan, bidang atap datar tersebut memiliki bentuk persegi panjang.");
            ivContentJaring3.setVisibility(View.VISIBLE);
            setOptimizedImage(R.drawable.img_papak, ivContentJaring3);
            
            if (btnLihat3d != null) btnLihat3d.setVisibility(View.GONE);
            
        } else {
            tvTitle.setText("Materi " + type);
        }
    }

    private void switchTab(int index) {
        stopAudio();
        
        // Reset all tabs
        int inactiveColor = ContextCompat.getColor(this, R.color.text_medium);
        int activeColor = ContextCompat.getColor(this, R.color.primary);
        
        icTabPengertian.setColorFilter(inactiveColor);
        tvTabPengertian.setTextColor(inactiveColor);
        tvTabPengertian.setTypeface(null, android.graphics.Typeface.NORMAL);
        
        icTabCiriciri.setColorFilter(inactiveColor);
        tvTabCiriciri.setTextColor(inactiveColor);
        tvTabCiriciri.setTypeface(null, android.graphics.Typeface.NORMAL);
        
        icTabJaring.setColorFilter(inactiveColor);
        tvTabJaring.setTextColor(inactiveColor);
        tvTabJaring.setTypeface(null, android.graphics.Typeface.NORMAL);
        
        layoutPengertian.setVisibility(View.GONE);
        layoutCiriciri.setVisibility(View.GONE);
        layoutJaring.setVisibility(View.GONE);

        // Activate selected
        if (index == 0) {
            currentTabName = "pengertian";
            icTabPengertian.setColorFilter(activeColor);
            tvTabPengertian.setTextColor(activeColor);
            tvTabPengertian.setTypeface(null, android.graphics.Typeface.BOLD);
            layoutPengertian.setVisibility(View.VISIBLE);
        } else if (index == 1) {
            currentTabName = "ciri";
            icTabCiriciri.setColorFilter(activeColor);
            tvTabCiriciri.setTextColor(activeColor);
            tvTabCiriciri.setTypeface(null, android.graphics.Typeface.BOLD);
            layoutCiriciri.setVisibility(View.VISIBLE);
        } else if (index == 2) {
            currentTabName = "jaring";
            icTabJaring.setColorFilter(activeColor);
            tvTabJaring.setTextColor(activeColor);
            tvTabJaring.setTypeface(null, android.graphics.Typeface.BOLD);
            layoutJaring.setVisibility(View.VISIBLE);
        }
    }

    private void toggleAudio() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                if (tvAudioText != null) tvAudioText.setText("Putar Suara");
                if (ivAudioIcon != null) ivAudioIcon.setImageResource(R.drawable.ic_speaker);
            } else {
                mediaPlayer.start();
                if (tvAudioText != null) tvAudioText.setText("Jeda Suara");
                if (ivAudioIcon != null) ivAudioIcon.setImageResource(R.drawable.ic_pause);
            }
        } else {
            playAudioForCurrentTab();
        }
    }

    private void playAudioForCurrentTab() {
        String shapeName = "balok";
        if (currentShape.contains("limas")) shapeName = "limas";
        else if (currentShape.contains("kubus")) shapeName = "kubus";
        else if (currentShape.contains("gedung")) shapeName = "gedung";
        else if (currentShape.contains("bangun datar") || currentShape.contains("bangundatar")) shapeName = "bangundatar";

        String tabIdentifier = currentTabName;
        if (shapeName.equals("gedung") && currentTabName.equals("jaring")) {
            tabIdentifier = "komponen";
        }

        String audioName = "audio_" + shapeName + "_" + tabIdentifier;
        int resId = getResources().getIdentifier(audioName, "raw", getPackageName());

        if (resId == 0) {
            // Coba panggil file audio default tanpa embel-embel tab jika tidak ada
            resId = getResources().getIdentifier("audio_" + shapeName, "raw", getPackageName());
        }

        if (resId != 0) {
            mediaPlayer = android.media.MediaPlayer.create(this, resId);
            if (mediaPlayer != null) {
                mediaPlayer.start();
                if (tvAudioText != null) {
                    ivAudioIcon.setImageResource(R.drawable.ic_pause);
                    tvAudioText.setText("Jeda Suara");
                }
                mediaPlayer.setOnCompletionListener(mp -> {
                    if (tvAudioText != null) tvAudioText.setText("Putar Suara");
                    if (ivAudioIcon != null) ivAudioIcon.setImageResource(R.drawable.ic_speaker);
                });
            }
        } else {
            android.widget.Toast.makeText(this, "Maaf, suara untuk materi ini belum tersedia.", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void stopAudio() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (tvAudioText != null) {
            tvAudioText.setText("Putar Suara");
        }
        if (ivAudioIcon != null) {
            ivAudioIcon.setImageResource(R.drawable.ic_speaker);
        }
    }

    private void bukaViewer3D() {
        android.content.Intent intent = new android.content.Intent(this, Viewer3DActivity.class);
        String t = currentShape;
        String tipe = "GEDUNG";
        String nama = "Gedung Papak";
        
        if (t.contains("limas")) {
            tipe = "LIMAS";
            nama = "Limas Segi Empat";
        } else if (t.contains("balok")) {
            tipe = "BALOK";
            nama = "Balok";
        } else if (t.contains("kubus")) {
            tipe = "KUBUS";
            nama = "Kubus";
        }
        
        intent.putExtra("TIPE_BANGUN", tipe);
        intent.putExtra("NAMA_BANGUN", nama);
        
        String bagian = "";
        if (currentTabName.equals("pengertian")) bagian = "Bentuk Utuh";
        else if (currentTabName.equals("ciri")) bagian = "Karakteristik";
        else if (currentTabName.equals("jaring")) bagian = "Jaring-jaring";
        intent.putExtra("BAGIAN_GEDUNG", bagian);
        
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAudio();
    }

    private void setOptimizedImage(int resId, ImageView imageView) {
        android.graphics.BitmapFactory.Options options = new android.graphics.BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        android.graphics.BitmapFactory.decodeResource(getResources(), resId, options);
        
        options.inSampleSize = 1;
        if (options.outHeight > 1000 || options.outWidth > 1000) {
            final int halfHeight = options.outHeight / 2;
            final int halfWidth = options.outWidth / 2;
            while ((halfHeight / options.inSampleSize) >= 1000 && (halfWidth / options.inSampleSize) >= 1000) {
                options.inSampleSize *= 2;
            }
        }
        
        options.inJustDecodeBounds = false;
        imageView.setImageBitmap(android.graphics.BitmapFactory.decodeResource(getResources(), resId, options));
    }
}
