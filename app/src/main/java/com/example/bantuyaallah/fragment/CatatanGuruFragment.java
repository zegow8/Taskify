package com.example.bantuyaallah.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.bantuyaallah.R;
import com.example.bantuyaallah.adapter.CatatanGuruAdapter;
import com.example.bantuyaallah.database.DatabaseHelper;
import com.example.bantuyaallah.model.CatatanGuru;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CatatanGuruFragment extends Fragment {
    private EditText etCatatan, etKomentar;
    private Button btnSimpanCatatan, btnSimpanKomentar;
    private RecyclerView recyclerView;
    private CatatanGuruAdapter adapter;
    private List<CatatanGuru> catatanList;
    private DatabaseHelper databaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_catatan_guru, container, false);

        databaseHelper = new DatabaseHelper(getContext());

        etCatatan = view.findViewById(R.id.etCatatan);
        etKomentar = view.findViewById(R.id.etKomentar);
        btnSimpanCatatan = view.findViewById(R.id.btnSimpanCatatan);
        btnSimpanKomentar = view.findViewById(R.id.btnSimpanKomentar);
        recyclerView = view.findViewById(R.id.recyclerViewCatatan);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        catatanList = new ArrayList<>();
        adapter = new CatatanGuruAdapter(getContext(), catatanList);
        recyclerView.setAdapter(adapter);

        // Load data dari database
        loadCatatanData();

        btnSimpanCatatan.setOnClickListener(v -> simpanCatatan());

        btnSimpanKomentar.setOnClickListener(v -> simpanKomentar());

        // Setup listener untuk edit/delete
        adapter.setOnItemClickListener(new CatatanGuruAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(int position) {
                editCatatan(position);
            }

            @Override
            public void onDeleteClick(int position) {
                deleteCatatan(position);
            }
        });

        return view;
    }

    private void simpanCatatan() {
        String catatan = etCatatan.getText().toString().trim();
        String komentar = etKomentar.getText().toString().trim();

        if (!catatan.isEmpty()) {
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            CatatanGuru catatanGuru = new CatatanGuru(catatan, komentar, timestamp);

            long result = databaseHelper.addCatatanGuru(catatanGuru);
            if (result != -1) {
                Toast.makeText(getContext(), "Catatan disimpan", Toast.LENGTH_SHORT).show();
                etCatatan.setText("");
                etKomentar.setText("");
                loadCatatanData(); // Refresh list
            } else {
                Toast.makeText(getContext(), "Gagal menyimpan catatan", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(getContext(), "Catatan tidak boleh kosong", Toast.LENGTH_SHORT).show();
        }
    }

    private void simpanKomentar() {
        String komentar = etKomentar.getText().toString().trim();

        if (!komentar.isEmpty()) {
            String catatan = etCatatan.getText().toString().trim();
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            CatatanGuru catatanGuru = new CatatanGuru(catatan, komentar, timestamp);

            long result = databaseHelper.addCatatanGuru(catatanGuru);
            if (result != -1) {
                Toast.makeText(getContext(), "Komentar disimpan", Toast.LENGTH_SHORT).show();
                etCatatan.setText("");
                etKomentar.setText("");
                loadCatatanData(); // Refresh list
            } else {
                Toast.makeText(getContext(), "Gagal menyimpan komentar", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(getContext(), "Komentar tidak boleh kosong", Toast.LENGTH_SHORT).show();
        }
    }

    private void editCatatan(int position) {
        CatatanGuru catatan = adapter.getItemAtPosition(position);
        if (catatan != null) {
            etCatatan.setText(catatan.getCatatan());
            etKomentar.setText(catatan.getKomentarKelas());

            // Hapus catatan lama untuk edit
            databaseHelper.deleteCatatanGuru(catatan.getId());
            loadCatatanData();

            Toast.makeText(getContext(), "Edit catatan - isi form dan simpan", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteCatatan(int position) {
        CatatanGuru catatan = adapter.getItemAtPosition(position);
        if (catatan != null) {
            databaseHelper.deleteCatatanGuru(catatan.getId());
            loadCatatanData();
            Toast.makeText(getContext(), "Catatan dihapus", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadCatatanData() {
        catatanList.clear();
        catatanList.addAll(databaseHelper.getAllCatatanGuru());
        adapter.updateList(catatanList);

        if (catatanList.isEmpty()) {
            Toast.makeText(getContext(), "Belum ada catatan", Toast.LENGTH_SHORT).show();
        }
    }
}