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
    public static ArrayList<Soal> getDaftarSoal() {
        ArrayList<Soal> daftar = new ArrayList<>();

        daftar.add(new Soal("Saat berkunjung ke Gedung Papak, Kresna melihat bagian bawah tiang bendera yang berbentuk ...", new String[]{"Kubus", "Balok", "Limas"}, 1, "Bagian bawah tiang bendera berbentuk balok karena mempunyai 6 sisi nya berbentuk persegi panjang.", "soal_1"));
        daftar.add(new Soal("Bagian atap Gedung Papak pada gambar berbentuk bangun ruang apa?", new String[]{"Balok", "Kubus", "Limas"}, 2, "Atap Gedung Papak berbentuk limas karena limas memiliki sisi-sisi berbentuk segitiga dan satu titik puncak.", "soal_2"));
        daftar.add(new Soal("Berbentuk apakah bangun berikut ini?", new String[]{"Persegi", "Persegi Panjang", "Segitiga"}, 1, "Bangun ini adalah persegi panjang karena mempunyai 2 sisi panjang dan 2 sisi pendek.", "soal_3"));
        daftar.add(new Soal("Kubus pada gambar memiliki jumlah sudut sebanyak… titik sudut", new String[]{"8", "6", "4"}, 0, "Karena salah satu unsur-unsur kubus yaitu mempunyai 8 titik sudut.", "soal_4"));
        daftar.add(new Soal("Tiang Gedung Papak pada gambar berbentuk…", new String[]{"Kubus", "Balok", "Limas"}, 1, "Tiang Gedung Papak berbentuk balok karena balok mempunyai 6 sisi berbentuk persegi panjang.", "soal_5"));
        daftar.add(new Soal("Berbentuk apakah bangun datar atap berikut ini…", new String[]{"Segitiga", "Persegi", "Persegi Panjang"}, 0, "Berbentuk segitiga karena mempunyai 3 sisi dan 3 titik sudut.", "soal_6"));
        daftar.add(new Soal("Bangun ruang yang memiliki puncak adalah ....", new String[]{"Limas", "Kubus", "Balok"}, 0, "Karena salah satu unsur-unsur limas yaitu mempunyai satu titik puncak.", null));
        daftar.add(new Soal("Bagian pada Gedung Papak dibawah ini berbentuk ....", new String[]{"Kubus", "Balok", "Limas"}, 0, "Bagian Gedung Papak ini berbentuk kubus karena semua sisinya berbentuk persegi.", "soal_8"));
        daftar.add(new Soal("Bangun datar Persegi Panjang memiliki ciri-ciri...", new String[]{"Semua sisi sama panjang", "Dua pasang sisi sejajar sama panjang", "Memiliki 3 sisi"}, 1, "Persegi panjang mempunyai 2 sisi panjang dan 2 sisi pendek.", "soal_9"));
        daftar.add(new Soal("Gambar jaring-jaring berikut merupakan jaring-jaring dari bangun ruang..", new String[]{"Balok", "Kubus", "Limas"}, 2, "Jaring-jaring ini dapat dilipat menjadi limas karena mempunyai alas berbentuk persegi dan sisi berbentuk segitiga.", "soal_10"));
        daftar.add(new Soal("Jumlah sisi bangun ruang kubus adalah…", new String[]{"4", "5", "6"}, 2, "Kubus mempunyai 6 sisi yang semuanya berbentuk persegi.", "soal_11"));
        daftar.add(new Soal("Perhatikan bangun atap. Bangun tersebut disebut segitiga karena…", new String[]{"Semua sisinya sama panjang", "Mempunyai 2 pasang sisi sejajar", "Mempunyai 3 sisi"}, 2, "Bangun ini adalah segitiga karena mempunyai 3 sisi dan 3 titik sudut.", "soal_12"));
        daftar.add(new Soal("Bangun yang memiliki empat sisi sama panjang adalah…", new String[]{"Persegi Panjang", "Segitiga", "Persegi"}, 2, "Bangun ini disebut persegi karena mempunyai 4 sisi yang sama panjang.", null));
        daftar.add(new Soal("Mengapa jendela Gedung Papak disebut persegi panjang?", new String[]{"Semua sisinya sama panjang", "Mempunyai 2 pasang sisi yang sama panjang", "Mempunyai 3 sisi"}, 1, "Jendela Gedung Papak berbentuk persegi panjang karena mempunyai 2 sisi panjang dan 2 sisi pendek yang saling berhadapan sama panjang.", "soal_14"));
        daftar.add(new Soal("Susun kembali pintu Gedung Papak berikut! (Drag and Drop)", new String[]{"A", "B", "C"}, 0, "Hebat, kamu berhasil menyusun pintu!", "soal_15_dragdrop"));
        daftar.add(new Soal("Balok pada gambar memiliki sudut yang berjumlah… titik sudut.", new String[]{"8", "2", "6"}, 0, "Karena salah satu unsur-unsur balok yaitu mempunyai 8 titik sudut.", "soal_16"));
        daftar.add(new Soal("Jaring-jaring bangun ruang apakah gambar berikut?", new String[]{"Balok", "Kubus", "Limas"}, 1, "Jaring-jaring ini dapat dilipat menjadi kubus karena terdiri dari 6 sisi berbentuk persegi.", "soal_17"));
        daftar.add(new Soal("Gambar berikut merupakan jaring-jaring dari bangun ruang apa?", new String[]{"Kubus", "Balok", "Limas"}, 1, "Jaring-jaring ini dapat dilipat menjadi balok karena memiliki 6 sisi berbentuk persegi panjang.", "soal_18"));
        daftar.add(new Soal("Untuk membuat bagian atap yang runcing pada miniatur, bangun ruang yang digunakan adalah ....", new String[]{"Kubus", "Balok", "Limas"}, 2, "Atap miniatur Gedung Papak menggunakan bangun ruang limas karena limas mempunyai satu titik puncak dan sisi-sisinya berbentuk segitiga.", null));
        daftar.add(new Soal("Limas memiliki sisi samping berbentuk ....", new String[]{"Lingkaran", "Persegi", "Segitiga"}, 2, "Sisi samping limas berbentuk segitiga. Itulah salah satu ciri bangun ruang limas.", null));
        daftar.add(new Soal("Setiap sisi pada kubus berbentuk ...", new String[]{"Persegi", "Segitiga", "Lingkaran"}, 0, "Setiap sisi kubus berbentuk persegi. Kubus mempunyai 6 sisi yang semuanya berbentuk persegi.", null));
        daftar.add(new Soal("Gedung Papak berada di Kota?", new String[]{"Semarang", "Bandung", "Salatiga"}, 2, "Benar! Gedung Papak berada di Kota Salatiga dan gedung ini sekarang menjadi salah satu bangunan penting di Kota Salatiga.", null));
        daftar.add(new Soal("Gedung Papak sekarang menjadi?", new String[]{"Kantor Wali Kota", "Rumah Sakit", "Kantor Pos"}, 0, "Benar! Sekarang Gedung Papak digunakan sebagai Kantor Wali Kota Salatiga untuk menjalankan pemerintahan kota.", null));
        daftar.add(new Soal("Gedung Papak memiliki ciri khas arsitektur bangunan?", new String[]{"Modern", "Kolonial", "Tradisional"}, 1, "Benar! Gedung Papak memiliki gaya bangunan kolonial Belanda yang menjadi ciri khasnya sejak dahulu.", null));
        daftar.add(new Soal("Gedung Papak dominan berwarna?", new String[]{"Putih", "Merah", "Hitam"}, 0, "Benar! Gedung Papak memiliki gaya bangunan kolonial Belanda yang didominasi oleh cat warna putih.", null));

        return daftar;
    }
}
