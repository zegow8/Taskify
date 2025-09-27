package com.example.bantuyaallah.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MateriFragment extends Fragment {
    private RecyclerView recyclerView;
    private MateriAdapter adapter;
    private DatabaseHelper databaseHelper;
    private FloatingActionButton fabAdd;
    private List<Materi> materiList; // Tambahkan deklarasi ini

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_materi, container, false);

        databaseHelper = new DatabaseHelper(getContext());

        recyclerView = view.findViewById(R.id.recyclerView);
        fabAdd = view.findViewById(R.id.fabAdd);

        // Inisialisasi materiList
        materiList = databaseHelper.getAllMateri();

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new MateriAdapter(getContext(), materiList);
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), AddEditMateriActivity.class));
        });

        adapter.setOnItemClickListener(new MateriAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(int position) {
                Materi materi = adapter.getItemAtPosition(position);
                Intent intent = new Intent(getContext(), AddEditMateriActivity.class);
                intent.putExtra("MATERI_ID", materi.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(int position) {
                Materi materi = adapter.getItemAtPosition(position);
                databaseHelper.deleteMateri(materi.getId());
                Toast.makeText(getContext(), "Materi dihapus", Toast.LENGTH_SHORT).show();
                refreshData();
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    private void refreshData() {
        materiList = databaseHelper.getAllMateri();
        adapter.updateList(materiList);
    }
}