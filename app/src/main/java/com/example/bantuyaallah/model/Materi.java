package com.example.bantuyaallah.model;

public class Materi {
    private int id;
    private String namaPelajaran;
    private String judulMateri;
    private String halaman;
    private String deskripsi;
    private String guruPengajar;
    private String deadline;
    private String jenisTugas;
    private int isKelompok; // 0 = Individu, 1 = Kelompok
    private String anggotaKelompok;
    private int statusSelesai; // 0 = Belum Kelar, 1 = Dah Kelar

    public Materi() {}

    public Materi(String namaPelajaran, String judulMateri, String halaman, String deskripsi,
                  String guruPengajar, String deadline, String jenisTugas, int isKelompok,
                  String anggotaKelompok, int statusSelesai) {
        this.namaPelajaran = namaPelajaran;
        this.judulMateri = judulMateri;
        this.halaman = halaman;
        this.deskripsi = deskripsi;
        this.guruPengajar = guruPengajar;
        this.deadline = deadline;
        this.jenisTugas = jenisTugas;
        this.isKelompok = isKelompok;
        this.anggotaKelompok = anggotaKelompok;
        this.statusSelesai = statusSelesai;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNamaPelajaran() { return namaPelajaran; }
    public void setNamaPelajaran(String namaPelajaran) { this.namaPelajaran = namaPelajaran; }

    public String getJudulMateri() { return judulMateri; }
    public void setJudulMateri(String judulMateri) { this.judulMateri = judulMateri; }

    public String getHalaman() { return halaman; }
    public void setHalaman(String halaman) { this.halaman = halaman; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public String getGuruPengajar() { return guruPengajar; }
    public void setGuruPengajar(String guruPengajar) { this.guruPengajar = guruPengajar; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public String getJenisTugas() { return jenisTugas; }
    public void setJenisTugas(String jenisTugas) { this.jenisTugas = jenisTugas; }

    public int getIsKelompok() { return isKelompok; }
    public void setIsKelompok(int isKelompok) { this.isKelompok = isKelompok; }

    public String getAnggotaKelompok() { return anggotaKelompok; }
    public void setAnggotaKelompok(String anggotaKelompok) { this.anggotaKelompok = anggotaKelompok; }

    public int getStatusSelesai() { return statusSelesai; }
    public void setStatusSelesai(int statusSelesai) { this.statusSelesai = statusSelesai; }
}