package com.example.bantuyaallah.model;

public class Materi {
    private int id;
    private String namaPelajaran;
    private String judulMateri;
    private String deskripsi;
    private String guruPengajar;
    private String deadline;

    public Materi() {}

    public Materi(String namaPelajaran, String judulMateri, String deskripsi,
                  String guruPengajar, String deadline) {
        this.namaPelajaran = namaPelajaran;
        this.judulMateri = judulMateri;
        this.deskripsi = deskripsi;
        this.guruPengajar = guruPengajar;
        this.deadline = deadline;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNamaPelajaran() { return namaPelajaran; }
    public void setNamaPelajaran(String namaPelajaran) { this.namaPelajaran = namaPelajaran; }

    public String getJudulMateri() { return judulMateri; }
    public void setJudulMateri(String judulMateri) { this.judulMateri = judulMateri; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public String getGuruPengajar() { return guruPengajar; }
    public void setGuruPengajar(String guruPengajar) { this.guruPengajar = guruPengajar; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
}