package com.asmara.app;

import java.util.ArrayList;

/**
 * Sumber tunggal untuk semua data soal kuis ASMARA.
 * Semua Activity kuis (KuisActivity, KuisGridActivity) 
 * WAJIB mengambil soal dari kelas ini agar tidak ada duplikasi.
 */
public final class SoalRepository {

    private SoalRepository() {} // Mencegah instansiasi

    /**
     * Mengembalikan daftar lengkap 25 soal kuis.
     * @return ArrayList berisi objek Soal
     */
    private static ArrayList<Soal> cachedSoal = new ArrayList<>();
    private static boolean isLoaded = false;

    public static void initFirebaseSoal() {
        com.google.firebase.database.DatabaseReference ref = com.google.firebase.database.FirebaseDatabase.getInstance("https://asmara-44eec-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("bank_soal");
        ref.keepSynced(true); // OFFLINE SUPPORT
        ref.addValueEventListener(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                cachedSoal.clear();
                for (com.google.firebase.database.DataSnapshot data : snapshot.getChildren()) {
                    SoalFirebase sf = data.getValue(SoalFirebase.class);
                    if (sf != null) {
                        String[] pilihanArray = new String[3];
                        if (sf.getPilihan() != null && sf.getPilihan().size() >= 3) {
                            pilihanArray[0] = sf.getPilihan().get(0);
                            pilihanArray[1] = sf.getPilihan().get(1);
                            pilihanArray[2] = sf.getPilihan().get(2);
                        }
                        String img = sf.getImageUrl();
                        if (img != null && img.isEmpty()) img = null;
                        
                        Soal soal = new Soal(sf.getPertanyaan(), pilihanArray, sf.getKunciJawaban(), sf.getPenjelasan(), img);
                        cachedSoal.add(soal);
                    }
                }
                isLoaded = true;
            }
            @Override
            public void onCancelled(com.google.firebase.database.DatabaseError error) {}
        });
    }

    public static ArrayList<Soal> getDaftarSoal() {
        if (!isLoaded || cachedSoal.isEmpty()) {
            // Fallback ke soal hardcode sementara jika internet mati saat pertama kali buka
            ArrayList<Soal> fallback = new ArrayList<>();
            fallback.add(new Soal("Loading soal dari server...", new String[]{"Tunggu", "Bentar", "Loading"}, 0, "Soal sedang diunduh...", null));
            return fallback;
        }
        return cachedSoal;
    }
}
