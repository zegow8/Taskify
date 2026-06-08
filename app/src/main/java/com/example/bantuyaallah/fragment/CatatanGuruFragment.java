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
    private EditText etCatatan;
    private Button btnSimpanCatatan;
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
        btnSimpanCatatan = view.findViewById(R.id.btnSimpanCatatan);
        recyclerView = view.findViewById(R.id.recyclerViewCatatan);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        catatanList = new ArrayList<>();
        adapter = new CatatanGuruAdapter(getContext(), catatanList);
        recyclerView.setAdapter(adapter);

        // Load data dari database
        loadCatatanData();

        btnSimpanCatatan.setOnClickListener(v -> simpanCatatan());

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

        if (!catatan.isEmpty()) {
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            // Gunakan komentar kosong karena form input komentar tidak ada di layout
            CatatanGuru catatanGuru = new CatatanGuru(catatan, "", timestamp);

            long result = databaseHelper.addCatatanGuru(catatanGuru);
            if (result != -1) {
                Toast.makeText(getContext(), "Catatan disimpan", Toast.LENGTH_SHORT).show();
                etCatatan.setText("");
                loadCatatanData(); // Refresh list
            } else {
                Toast.makeText(getContext(), "Gagal menyimpan catatan", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(getContext(), "Catatan tidak boleh kosong", Toast.LENGTH_SHORT).show();
        }
    }

    private void editCatatan(int position) {
        CatatanGuru catatan = adapter.getItemAtPosition(position);
        if (catatan != null) {
            etCatatan.setText(catatan.getCatatan());

            // Hapus catatan lama untuk diedit (user akan menyimpan ulang catatan barunya)
            databaseHelper.deleteCatatanGuru(catatan.getId());
            loadCatatanData();

            Toast.makeText(getContext(), "Silakan ubah catatan pada kolom input di atas lalu simpan", Toast.LENGTH_SHORT).show();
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

    public void refreshData() {
        loadCatatanData();
    }

    public void performSearch(String query) {
        if (databaseHelper != null && adapter != null) {
            catatanList.clear();
            if (query.isEmpty()) {
                catatanList.addAll(databaseHelper.getAllCatatanGuru());
            } else {
                catatanList.addAll(databaseHelper.searchCatatanGuru(query));
            }
            adapter.updateList(catatanList);
        }
    }

    private void loadCatatanData() {
        catatanList.clear();
        catatanList.addAll(databaseHelper.getAllCatatanGuru());
        adapter.updateList(catatanList);
    }
}