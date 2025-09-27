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
    private static final int DATABASE_VERSION = 2;

    // Table Users
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_EMAIL = "email";

    // Table Materi
    private static final String TABLE_MATERI = "materi";
    private static final String COLUMN_MATERI_ID = "materi_id";
    private static final String COLUMN_NAMA_PELAJARAN = "nama_pelajaran";
    private static final String COLUMN_JUDUL_MATERI = "judul_materi";
    private static final String COLUMN_DESKRIPSI = "deskripsi";
    private static final String COLUMN_GURU_PENGAJAR = "guru_pengajar";
    private static final String COLUMN_DEADLINE = "deadline";

    // Table CatatanGuru
    private static final String TABLE_CATATAN_GURU = "catatan_guru";
    private static final String COLUMN_CATATAN_ID = "catatan_id";
    private static final String COLUMN_CATATAN = "catatan";
    private static final String COLUMN_KOMMENTAR_KELAS = "komentar_kelas";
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
                + COLUMN_DESKRIPSI + " TEXT,"
                + COLUMN_GURU_PENGAJAR + " TEXT,"
                + COLUMN_DEADLINE + " TEXT" + ")";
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
        // Hati-hati coy, jangan drop table yang sudah ada data
        if (oldVersion < 2) {
            // Upgrade dari version 1 ke 2 - tambah table catatan_guru
            String CREATE_CATATAN_GURU_TABLE = "CREATE TABLE " + TABLE_CATATAN_GURU + "("
                    + COLUMN_CATATAN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_CATATAN + " TEXT,"
                    + COLUMN_KOMMENTAR_KELAS + " TEXT,"
                    + COLUMN_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP" + ")";
            db.execSQL(CREATE_CATATAN_GURU_TABLE);
        }
        // Untuk version upgrade selanjutnya bisa ditambah di sini
    }

    // User operations - TETAP SAMA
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

    // Materi operations - TETAP SAMA
    public long addMateri(Materi materi) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAMA_PELAJARAN, materi.getNamaPelajaran());
        values.put(COLUMN_JUDUL_MATERI, materi.getJudulMateri());
        values.put(COLUMN_DESKRIPSI, materi.getDeskripsi());
        values.put(COLUMN_GURU_PENGAJAR, materi.getGuruPengajar());
        values.put(COLUMN_DEADLINE, materi.getDeadline());

        return db.insert(TABLE_MATERI, null, values);
    }

    public List<Materi> getAllMateri() {
        List<Materi> materiList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_MATERI + " ORDER BY " + COLUMN_MATERI_ID + " DESC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Materi materi = new Materi();
                materi.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MATERI_ID)));
                materi.setNamaPelajaran(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA_PELAJARAN)));
                materi.setJudulMateri(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_JUDUL_MATERI)));
                materi.setDeskripsi(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESKRIPSI)));
                materi.setGuruPengajar(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GURU_PENGAJAR)));
                materi.setDeadline(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEADLINE)));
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
            materi.setDeskripsi(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESKRIPSI)));
            materi.setGuruPengajar(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GURU_PENGAJAR)));
            materi.setDeadline(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEADLINE)));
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
        values.put(COLUMN_DESKRIPSI, materi.getDeskripsi());
        values.put(COLUMN_GURU_PENGAJAR, materi.getGuruPengajar());
        values.put(COLUMN_DEADLINE, materi.getDeadline());

        return db.update(TABLE_MATERI, values, COLUMN_MATERI_ID + " = ?",
                new String[]{String.valueOf(materi.getId())});
    }

    public void deleteMateri(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_MATERI, COLUMN_MATERI_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public List<Materi> searchMateri(String query) {
        List<Materi> materiList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String searchQuery = "SELECT * FROM " + TABLE_MATERI + " WHERE "
                + COLUMN_NAMA_PELAJARAN + " LIKE ? OR "
                + COLUMN_JUDUL_MATERI + " LIKE ? OR "
                + COLUMN_GURU_PENGAJAR + " LIKE ?";
        String[] selectionArgs = {"%" + query + "%", "%" + query + "%", "%" + query + "%"};

        Cursor cursor = db.rawQuery(searchQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                Materi materi = new Materi();
                materi.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MATERI_ID)));
                materi.setNamaPelajaran(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA_PELAJARAN)));
                materi.setJudulMateri(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_JUDUL_MATERI)));
                materi.setDeskripsi(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESKRIPSI)));
                materi.setGuruPengajar(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GURU_PENGAJAR)));
                materi.setDeadline(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEADLINE)));
                materiList.add(materi);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return materiList;
    }

    // ========== CATATAN GURU OPERATIONS ==========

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