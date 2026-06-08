package com.example.bantuyaallah.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bantuyaallah.R;
import com.example.bantuyaallah.database.DatabaseHelper;
import com.example.bantuyaallah.model.Materi;
import com.example.bantuyaallah.util.AlarmHelper;
import com.google.android.material.textfield.TextInputLayout;
import java.util.Calendar;
import java.util.Locale;

public class AddEditMateriActivity extends AppCompatActivity {
    private EditText etNamaPelajaran, etJudulMateri, etDeskripsi, etGuruPengajar, etDeadline;
    private EditText etJenisTugas, etHalaman, etAnggotaKelompok;
    private CheckBox cbIsKelompok;
    private TextInputLayout layoutAnggotaKelompok;
    private Button btnSave;
    private DatabaseHelper databaseHelper;
    private int materiId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_materi);

        databaseHelper = new DatabaseHelper(this);

        etNamaPelajaran = findViewById(R.id.etNamaPelajaran);
        etJudulMateri = findViewById(R.id.etJudulMateri);
        etDeskripsi = findViewById(R.id.etDeskripsi);
        etGuruPengajar = findViewById(R.id.etGuruPengajar);
        etDeadline = findViewById(R.id.etDeadline);
        etJenisTugas = findViewById(R.id.etJenisTugas);
        etHalaman = findViewById(R.id.etHalaman);
        cbIsKelompok = findViewById(R.id.cbIsKelompok);
        etAnggotaKelompok = findViewById(R.id.etAnggotaKelompok);
        layoutAnggotaKelompok = findViewById(R.id.layoutAnggotaKelompok);
        btnSave = findViewById(R.id.btnSave);

        // DatePicker untuk input deadline
        etDeadline.setOnClickListener(v -> showDatePickerDialog());

        // Toggle visibilitas anggota kelompok
        cbIsKelompok.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                layoutAnggotaKelompok.setVisibility(View.VISIBLE);
            } else {
                layoutAnggotaKelompok.setVisibility(View.GONE);
                etAnggotaKelompok.setText("");
            }
        });

        // Cek apakah mode edit tugas
        if (getIntent().hasExtra("MATERI_ID")) {
            materiId = getIntent().getIntExtra("MATERI_ID", -1);
            loadMateriData();
        }

        btnSave.setOnClickListener(v -> saveMateri());
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
                    etDeadline.setText(date);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private void loadMateriData() {
        if (materiId != -1) {
            Materi materi = databaseHelper.getMateri(materiId);
            if (materi != null) {
                etNamaPelajaran.setText(materi.getNamaPelajaran());
                etJudulMateri.setText(materi.getJudulMateri());
                etDeskripsi.setText(materi.getDeskripsi());
                etGuruPengajar.setText(materi.getGuruPengajar());
                etDeadline.setText(materi.getDeadline());
                etJenisTugas.setText(materi.getJenisTugas());
                etHalaman.setText(materi.getHalaman());
                cbIsKelompok.setChecked(materi.getIsKelompok() == 1);
                
                if (materi.getIsKelompok() == 1) {
                    layoutAnggotaKelompok.setVisibility(View.VISIBLE);
                    etAnggotaKelompok.setText(materi.getAnggotaKelompok());
                } else {
                    layoutAnggotaKelompok.setVisibility(View.GONE);
                }
            }
        }
    }

    private void saveMateri() {
        String namaPelajaran = etNamaPelajaran.getText().toString().trim();
        String judulMateri = etJudulMateri.getText().toString().trim();
        String deskripsi = etDeskripsi.getText().toString().trim();
        String guruPengajar = etGuruPengajar.getText().toString().trim();
        String deadline = etDeadline.getText().toString().trim();
        String jenisTugas = etJenisTugas.getText().toString().trim();
        String halaman = etHalaman.getText().toString().trim();
        int isKelompok = cbIsKelompok.isChecked() ? 1 : 0;
        String anggotaKelompok = isKelompok == 1 ? etAnggotaKelompok.getText().toString().trim() : "";

        if (namaPelajaran.isEmpty() || judulMateri.isEmpty() || deskripsi.isEmpty() ||
                guruPengajar.isEmpty() || deadline.isEmpty()) {
            Toast.makeText(this, "Harap isi semua field utama", Toast.LENGTH_SHORT).show();
            return;
        }

        Materi materi = new Materi();
        materi.setNamaPelajaran(namaPelajaran);
        materi.setJudulMateri(judulMateri);
        materi.setHalaman(halaman);
        materi.setDeskripsi(deskripsi);
        materi.setGuruPengajar(guruPengajar);
        materi.setDeadline(deadline);
        materi.setJenisTugas(jenisTugas);
        materi.setIsKelompok(isKelompok);
        materi.setAnggotaKelompok(anggotaKelompok);
        materi.setStatusSelesai(0); // Default belum selesai untuk tugas baru

        if (materiId == -1) {
            // Tambah tugas baru
            long result = databaseHelper.addMateri(materi);
            if (result != -1) {
                materi.setId((int) result);
                AlarmHelper.setAlarm(this, materi);
                Toast.makeText(this, "Tugas berhasil ditambahkan", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Gagal menambah tugas", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Update tugas lama
            materi.setId(materiId);
            Materi oldMateri = databaseHelper.getMateri(materiId);
            if (oldMateri != null) {
                materi.setStatusSelesai(oldMateri.getStatusSelesai());
            }

            int result = databaseHelper.updateMateri(materi);
            if (result > 0) {
                if (materi.getStatusSelesai() == 0) {
                    AlarmHelper.setAlarm(this, materi);
                } else {
                    AlarmHelper.cancelAlarm(this, materiId);
                }
                Toast.makeText(this, "Tugas berhasil diupdate", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Gagal update tugas", Toast.LENGTH_SHORT).show();
            }
        }
        finish();
    }
}