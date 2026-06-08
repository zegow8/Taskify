package com.example.bantuyaallah.fragment;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.bantuyaallah.R;
import com.example.bantuyaallah.activity.AddEditMateriActivity;
import com.example.bantuyaallah.adapter.MateriAdapter;
import com.example.bantuyaallah.database.DatabaseHelper;
import com.example.bantuyaallah.model.Materi;
import com.example.bantuyaallah.util.AlarmHelper;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MateriFragment extends Fragment {
    private RecyclerView recyclerView;
    private MateriAdapter adapter;
    private DatabaseHelper databaseHelper;
    private FloatingActionButton fabAdd;
    private List<Materi> materiList;
    private LinearLayout emptyStateView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_materi, container, false);

        databaseHelper = new DatabaseHelper(getContext());

        recyclerView = view.findViewById(R.id.recyclerView);
        fabAdd = view.findViewById(R.id.fabAdd);
        emptyStateView = view.findViewById(R.id.emptyStateView);

        // Fetch pending tasks
        materiList = databaseHelper.getAllMateri(0);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new MateriAdapter(getContext(), materiList);
        recyclerView.setAdapter(adapter);

        updateEmptyState();

        if (fabAdd != null) {
            fabAdd.setOnClickListener(v -> {
                startActivity(new Intent(getContext(), AddEditMateriActivity.class));
            });
        }

        adapter.setOnItemClickListener(new MateriAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(int position) {
                Materi materi = adapter.getItemAtPosition(position);
                if (materi != null) {
                    Intent intent = new Intent(getContext(), AddEditMateriActivity.class);
                    intent.putExtra("MATERI_ID", materi.getId());
                    startActivity(intent);
                }
            }

            @Override
            public void onDeleteClick(int position) {
                Materi materi = adapter.getItemAtPosition(position);
                if (materi != null) {
                    showDeleteConfirmation(materi);
                }
            }

            @Override
            public void onDoneToggle(int position, boolean isChecked) {
                Materi materi = adapter.getItemAtPosition(position);
                if (materi != null && isChecked) {
                    // Mark as completed
                    materi.setStatusSelesai(1);
                    databaseHelper.updateMateriStatus(materi.getId(), 1);
                    
                    // Cancel notification alarm
                    AlarmHelper.cancelAlarm(getContext(), materi.getId());
                    
                    Toast.makeText(getContext(), "Mantap! Tugas selesai 🎉", Toast.LENGTH_SHORT).show();
                    refreshData();

                    // Notify MainActivity to update tab counters and refresh completed tab
                    if (getActivity() instanceof com.example.bantuyaallah.activity.MainActivity) {
                        ((com.example.bantuyaallah.activity.MainActivity) getActivity()).refreshAllTabs();
                    }
                }
            }

            @Override
            public void onItemClick(int position) {
                Materi materi = adapter.getItemAtPosition(position);
                if (materi != null) {
                    showDetailBottomSheet(materi);
                }
            }
        });

        return view;
    }

    private void showDeleteConfirmation(Materi materi) {
        new AlertDialog.Builder(getContext())
                .setTitle("Hapus Tugas")
                .setMessage(getString(R.string.konfirmasi_hapus))
                .setPositiveButton(getString(R.string.ya), (dialog, which) -> {
                    databaseHelper.deleteMateri(materi.getId());
                    AlarmHelper.cancelAlarm(getContext(), materi.getId());
                    Toast.makeText(getContext(), "Tugas berhasil dihapus", Toast.LENGTH_SHORT).show();
                    refreshData();
                    if (getActivity() instanceof com.example.bantuyaallah.activity.MainActivity) {
                        ((com.example.bantuyaallah.activity.MainActivity) getActivity()).refreshAllTabs();
                    }
                })
                .setNegativeButton(getString(R.string.tidak), null)
                .show();
    }

    private void showDetailBottomSheet(Materi materi) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(getContext());
        View sheetView = getLayoutInflater().inflate(R.layout.layout_detail_materi, null);
        bottomSheetDialog.setContentView(sheetView);

        TextView tvPelajaran = sheetView.findViewById(R.id.tvDetailPelajaran);
        TextView tvJudul = sheetView.findViewById(R.id.tvDetailJudul);
        TextView tvJenis = sheetView.findViewById(R.id.tvDetailJenis);
        TextView tvHalaman = sheetView.findViewById(R.id.tvDetailHalaman);
        TextView tvGuru = sheetView.findViewById(R.id.tvDetailGuru);
        TextView tvDeadline = sheetView.findViewById(R.id.tvDetailDeadline);
        TextView tvDeskripsi = sheetView.findViewById(R.id.tvDetailDeskripsi);
        TextView tvStatus = sheetView.findViewById(R.id.tvDetailStatus);
        TextView tvAnggota = sheetView.findViewById(R.id.tvDetailAnggota);
        LinearLayout layoutAnggota = sheetView.findViewById(R.id.layoutDetailAnggota);
        Button btnTutup = sheetView.findViewById(R.id.btnDetailClose);

        tvPelajaran.setText(materi.getNamaPelajaran());
        tvJudul.setText(materi.getJudulMateri());
        tvJenis.setText(materi.getJenisTugas() != null && !materi.getJenisTugas().isEmpty() ? materi.getJenisTugas() : "Tugas Umum");
        tvHalaman.setText("Halaman: " + (materi.getHalaman() != null && !materi.getHalaman().isEmpty() ? materi.getHalaman() : "-"));
        tvGuru.setText("Guru: " + materi.getGuruPengajar());
        tvDeadline.setText("Deadline: " + materi.getDeadline());
        tvDeskripsi.setText(materi.getDeskripsi());
        tvStatus.setText("Status: Belum Kelar");
        tvStatus.setTextColor(getResources().getColor(R.color.maroon_primary));

        if (materi.getIsKelompok() == 1) {
            layoutAnggota.setVisibility(View.VISIBLE);
            tvAnggota.setText(materi.getAnggotaKelompok() != null && !materi.getAnggotaKelompok().isEmpty() ? materi.getAnggotaKelompok() : "-");
        } else {
            layoutAnggota.setVisibility(View.GONE);
        }

        btnTutup.setOnClickListener(v -> bottomSheetDialog.dismiss());
        bottomSheetDialog.show();
    }

    public void refreshData() {
        if (databaseHelper != null && adapter != null) {
            materiList = databaseHelper.getAllMateri(0);
            adapter.updateList(materiList);
            updateEmptyState();
        }
    }

    public void performSearch(String query) {
        if (databaseHelper != null && adapter != null) {
            if (query.isEmpty()) {
                materiList = databaseHelper.getAllMateri(0);
            } else {
                materiList = databaseHelper.searchMateri(query, 0);
            }
            adapter.updateList(materiList);
            updateEmptyState();
        }
    }

    private void updateEmptyState() {
        if (emptyStateView != null) {
            if (materiList.isEmpty()) {
                emptyStateView.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                emptyStateView.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }
}