package com.example.bantuyaallah.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.bantuyaallah.model.User;
import com.example.bantuyaallah.model.Materi;
import com.example.bantuyaallah.model.CatatanGuru;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "ruangmurid.db";
    private static final int DATABASE_VERSION = 3; // Incremented to 3 for schema updates

    // Table Users
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_EMAIL = "email";

    // Table Materi (PR Tasks)
    private static final String TABLE_MATERI = "materi";
    private static final String COLUMN_MATERI_ID = "materi_id";
    private static final String COLUMN_NAMA_PELAJARAN = "nama_pelajaran";
    private static final String COLUMN_JUDUL_MATERI = "judul_materi";
    private static final String COLUMN_HALAMAN = "halaman";
    private static final String COLUMN_DESKRIPSI = "deskripsi";
    private static final String COLUMN_GURU_PENGAJAR = "guru_pengajar";
    private static final String COLUMN_DEADLINE = "deadline";
    private static final String COLUMN_JENIS_TUGAS = "jenis_tugas";
    private static final String COLUMN_IS_KELOMPOK = "is_kelompok";
    private static final String COLUMN_ANGGOTA_KELOMPOK = "anggota_kelompok";
    private static final String COLUMN_STATUS_SELESAI = "status_selesai";

    // Table CatatanGuru (Catatan Motivasi)
    private static final String TABLE_CATATAN_GURU = "catatan_guru";
    private static final String COLUMN_CATATAN_ID = "catatan_id";
    private static final String COLUMN_CATATAN = "catatan";
    private static final String COLUMN_KOMMENTAR_KELAS = "komentar_kelas"; // Keep column name to avoid errors, but use it as title or leave empty
    private static final String COLUMN_TIMESTAMP = "timestamp";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create users table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USERNAME + " TEXT UNIQUE,"
                + COLUMN_PASSWORD + " TEXT,"
                + COLUMN_EMAIL + " TEXT" + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // Create materi table
        String CREATE_MATERI_TABLE = "CREATE TABLE " + TABLE_MATERI + "("
                + COLUMN_MATERI_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NAMA_PELAJARAN + " TEXT,"
                + COLUMN_JUDUL_MATERI + " TEXT,"
                + COLUMN_HALAMAN + " TEXT,"
                + COLUMN_DESKRIPSI + " TEXT,"
                + COLUMN_GURU_PENGAJAR + " TEXT,"
                + COLUMN_DEADLINE + " TEXT,"
                + COLUMN_JENIS_TUGAS + " TEXT,"
                + COLUMN_IS_KELOMPOK + " INTEGER DEFAULT 0,"
                + COLUMN_ANGGOTA_KELOMPOK + " TEXT,"
                + COLUMN_STATUS_SELESAI + " INTEGER DEFAULT 0" + ")";
        db.execSQL(CREATE_MATERI_TABLE);

        // Create catatan_guru table
        String CREATE_CATATAN_GURU_TABLE = "CREATE TABLE " + TABLE_CATATAN_GURU + "("
                + COLUMN_CATATAN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_CATATAN + " TEXT,"
                + COLUMN_KOMMENTAR_KELAS + " TEXT,"
                + COLUMN_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP" + ")";
        db.execSQL(CREATE_CATATAN_GURU_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MATERI);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATATAN_GURU);
        onCreate(db);
    }

    // User operations
    public boolean addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, user.getUsername());
        values.put(COLUMN_PASSWORD, user.getPassword());
        values.put(COLUMN_EMAIL, user.getEmail());

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs,
                null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public boolean checkUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USERNAME + " = ?";
        String[] selectionArgs = {username};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs,
                null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    // Materi operations
    public long addMateri(Materi materi) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAMA_PELAJARAN, materi.getNamaPelajaran());
        values.put(COLUMN_JUDUL_MATERI, materi.getJudulMateri());
        values.put(COLUMN_HALAMAN, materi.getHalaman());
        values.put(COLUMN_DESKRIPSI, materi.getDeskripsi());
        values.put(COLUMN_GURU_PENGAJAR, materi.getGuruPengajar());
        values.put(COLUMN_DEADLINE, materi.getDeadline());
        values.put(COLUMN_JENIS_TUGAS, materi.getJenisTugas());
        values.put(COLUMN_IS_KELOMPOK, materi.getIsKelompok());
        values.put(COLUMN_ANGGOTA_KELOMPOK, materi.getAnggotaKelompok());
        values.put(COLUMN_STATUS_SELESAI, materi.getStatusSelesai());

        return db.insert(TABLE_MATERI, null, values);
    }

    public List<Materi> getAllMateri(int statusSelesai) {
        List<Materi> materiList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_MATERI 
                + " WHERE " + COLUMN_STATUS_SELESAI + " = ?"
                + " ORDER BY " + COLUMN_MATERI_ID + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(statusSelesai)});

        if (cursor.moveToFirst()) {
            do {
                Materi materi = new Materi();
                materi.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MATERI_ID)));
                materi.setNamaPelajaran(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA_PELAJARAN)));
                materi.setJudulMateri(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_JUDUL_MATERI)));
                materi.setHalaman(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HALAMAN)));
                materi.setDeskripsi(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESKRIPSI)));
                materi.setGuruPengajar(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GURU_PENGAJAR)));
                materi.setDeadline(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEADLINE)));
                materi.setJenisTugas(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_JENIS_TUGAS)));
                materi.setIsKelompok(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_KELOMPOK)));
                materi.setAnggotaKelompok(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ANGGOTA_KELOMPOK)));
                materi.setStatusSelesai(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_STATUS_SELESAI)));
                materiList.add(materi);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return materiList;
    }

    public Materi getMateri(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_MATERI + " WHERE " + COLUMN_MATERI_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(id)});

        if (cursor != null && cursor.moveToFirst()) {
            Materi materi = new Materi();
            materi.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MATERI_ID)));
            materi.setNamaPelajaran(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA_PELAJARAN)));
            materi.setJudulMateri(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_JUDUL_MATERI)));
            materi.setHalaman(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HALAMAN)));
            materi.setDeskripsi(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESKRIPSI)));
            materi.setGuruPengajar(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GURU_PENGAJAR)));
            materi.setDeadline(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEADLINE)));
            materi.setJenisTugas(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_JENIS_TUGAS)));
            materi.setIsKelompok(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_KELOMPOK)));
            materi.setAnggotaKelompok(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ANGGOTA_KELOMPOK)));
            materi.setStatusSelesai(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_STATUS_SELESAI)));
            cursor.close();
            return materi;
        }
        return null;
    }

    public int updateMateri(Materi materi) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAMA_PELAJARAN, materi.getNamaPelajaran());
        values.put(COLUMN_JUDUL_MATERI, materi.getJudulMateri());
        values.put(COLUMN_HALAMAN, materi.getHalaman());
        values.put(COLUMN_DESKRIPSI, materi.getDeskripsi());
        values.put(COLUMN_GURU_PENGAJAR, materi.getGuruPengajar());
        values.put(COLUMN_DEADLINE, materi.getDeadline());
        values.put(COLUMN_JENIS_TUGAS, materi.getJenisTugas());
        values.put(COLUMN_IS_KELOMPOK, materi.getIsKelompok());
        values.put(COLUMN_ANGGOTA_KELOMPOK, materi.getAnggotaKelompok());
        values.put(COLUMN_STATUS_SELESAI, materi.getStatusSelesai());

        return db.update(TABLE_MATERI, values, COLUMN_MATERI_ID + " = ?",
                new String[]{String.valueOf(materi.getId())});
    }

    public int updateMateriStatus(int id, int status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS_SELESAI, status);
        return db.update(TABLE_MATERI, values, COLUMN_MATERI_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public void deleteMateri(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_MATERI, COLUMN_MATERI_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public List<Materi> searchMateri(String query, int statusSelesai) {
        List<Materi> materiList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String searchQuery = "SELECT * FROM " + TABLE_MATERI + " WHERE ("
                + COLUMN_NAMA_PELAJARAN + " LIKE ? OR "
                + COLUMN_JUDUL_MATERI + " LIKE ? OR "
                + COLUMN_GURU_PENGAJAR + " LIKE ?) AND "
                + COLUMN_STATUS_SELESAI + " = ?";
        String[] selectionArgs = {"%" + query + "%", "%" + query + "%", "%" + query + "%", String.valueOf(statusSelesai)};

        Cursor cursor = db.rawQuery(searchQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                Materi materi = new Materi();
                materi.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MATERI_ID)));
                materi.setNamaPelajaran(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA_PELAJARAN)));
                materi.setJudulMateri(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_JUDUL_MATERI)));
                materi.setHalaman(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HALAMAN)));
                materi.setDeskripsi(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESKRIPSI)));
                materi.setGuruPengajar(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GURU_PENGAJAR)));
                materi.setDeadline(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEADLINE)));
                materi.setJenisTugas(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_JENIS_TUGAS)));
                materi.setIsKelompok(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_KELOMPOK)));
                materi.setAnggotaKelompok(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ANGGOTA_KELOMPOK)));
                materi.setStatusSelesai(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_STATUS_SELESAI)));
                materiList.add(materi);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return materiList;
    }

    // ========== CATATAN OPERATIONS ==========

    public long addCatatanGuru(CatatanGuru catatan) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CATATAN, catatan.getCatatan());
        values.put(COLUMN_KOMMENTAR_KELAS, catatan.getKomentarKelas());

        return db.insert(TABLE_CATATAN_GURU, null, values);
    }

    public List<CatatanGuru> getAllCatatanGuru() {
        List<CatatanGuru> catatanList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_CATATAN_GURU + " ORDER BY " + COLUMN_TIMESTAMP + " DESC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                CatatanGuru catatan = new CatatanGuru();
                catatan.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CATATAN_ID)));
                catatan.setCatatan(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATATAN)));
                catatan.setKomentarKelas(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_KOMMENTAR_KELAS)));
                catatan.setTimestamp(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP)));
                catatanList.add(catatan);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return catatanList;
    }

    public CatatanGuru getCatatanGuru(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_CATATAN_GURU + " WHERE " + COLUMN_CATATAN_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(id)});

        if (cursor != null && cursor.moveToFirst()) {
            CatatanGuru catatan = new CatatanGuru();
            catatan.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CATATAN_ID)));
            catatan.setCatatan(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATATAN)));
            catatan.setKomentarKelas(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_KOMMENTAR_KELAS)));
            catatan.setTimestamp(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP)));
            cursor.close();
            return catatan;
        }
        return null;
    }

    public int updateCatatanGuru(CatatanGuru catatan) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CATATAN, catatan.getCatatan());
        values.put(COLUMN_KOMMENTAR_KELAS, catatan.getKomentarKelas());

        // Correctly update using unique ID to avoid deleting the note
        return db.update(TABLE_CATATAN_GURU, values, COLUMN_CATATAN_ID + " = ?",
                new String[]{String.valueOf(catatan.getId())});
    }

    public void deleteCatatanGuru(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CATATAN_GURU, COLUMN_CATATAN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public List<CatatanGuru> searchCatatanGuru(String query) {
        List<CatatanGuru> catatanList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String searchQuery = "SELECT * FROM " + TABLE_CATATAN_GURU + " WHERE "
                + COLUMN_CATATAN + " LIKE ? OR "
                + COLUMN_KOMMENTAR_KELAS + " LIKE ?";
        String[] selectionArgs = {"%" + query + "%", "%" + query + "%"};

        Cursor cursor = db.rawQuery(searchQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                CatatanGuru catatan = new CatatanGuru();
                catatan.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CATATAN_ID)));
                catatan.setCatatan(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATATAN)));
                catatan.setKomentarKelas(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_KOMMENTAR_KELAS)));
                catatan.setTimestamp(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP)));
                catatanList.add(catatan);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return catatanList;
    }
}
