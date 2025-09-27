package com.example.bantuyaallah.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bantuyaallah.R;
import com.example.bantuyaallah.database.DatabaseHelper;
import com.example.bantuyaallah.model.Materi;

public class AddEditMateriActivity extends AppCompatActivity {
    private EditText etNamaPelajaran, etJudulMateri, etDeskripsi, etGuruPengajar, etDeadline;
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
        btnSave = findViewById(R.id.btnSave);

        // Check if editing existing materi
        if (getIntent().hasExtra("MATERI_ID")) {
            materiId = getIntent().getIntExtra("MATERI_ID", -1);
            loadMateriData();
        }

        btnSave.setOnClickListener(v -> saveMateri());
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
            }
        }
    }

    private void saveMateri() {
        String namaPelajaran = etNamaPelajaran.getText().toString().trim();
        String judulMateri = etJudulMateri.getText().toString().trim();
        String deskripsi = etDeskripsi.getText().toString().trim();
        String guruPengajar = etGuruPengajar.getText().toString().trim();
        String deadline = etDeadline.getText().toString().trim();

        if (namaPelajaran.isEmpty() || judulMateri.isEmpty() || deskripsi.isEmpty() ||
                guruPengajar.isEmpty() || deadline.isEmpty()) {
            Toast.makeText(this, "Harap isi semua field", Toast.LENGTH_SHORT).show();
            return;
        }

        Materi materi = new Materi(namaPelajaran, judulMateri, deskripsi, guruPengajar, deadline);

        if (materiId == -1) {
            // Add new materi
            long result = databaseHelper.addMateri(materi);
            if (result != -1) {
                Toast.makeText(this, "Materi berhasil ditambahkan", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Gagal menambah materi", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Update existing materi
            materi.setId(materiId);
            int result = databaseHelper.updateMateri(materi);
            if (result > 0) {
                Toast.makeText(this, "Materi berhasil diupdate", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Gagal update materi", Toast.LENGTH_SHORT).show();
            }
        }
        finish();
    }
}