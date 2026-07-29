package com.asmara.app;

public class PlayerScore {
    private String nama;
    private int total_xp;
    private String title;

    public PlayerScore() {
        // Required for Firebase
    }

    public PlayerScore(String nama, int total_xp, String title) {
        this.nama = nama;
        this.total_xp = total_xp;
        this.title = title;
    }

    public String getNama() {
        return nama;
    }

    public int getTotal_xp() {
        return total_xp;
    }

    public String getTitle() {
        return title;
    }
}
