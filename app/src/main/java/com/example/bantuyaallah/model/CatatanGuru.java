package com.example.bantuyaallah.model;

public class CatatanGuru {
    private int id;
    private String catatan;
    private String komentarKelas;
    private String timestamp;

    public CatatanGuru() {}

    public CatatanGuru(String catatan, String komentarKelas, String timestamp) {
        this.catatan = catatan;
        this.komentarKelas = komentarKelas;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public String getKomentarKelas() { return komentarKelas; }
    public void setKomentarKelas(String komentarKelas) { this.komentarKelas = komentarKelas; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}