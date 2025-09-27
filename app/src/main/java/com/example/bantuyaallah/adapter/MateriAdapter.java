package com.example.bantuyaallah.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.bantuyaallah.R;
import com.example.bantuyaallah.activity.AddEditMateriActivity;
import com.example.bantuyaallah.model.Materi;
import java.util.List;

public class MateriAdapter extends RecyclerView.Adapter<MateriAdapter.ViewHolder> {
    private Context context;
    private List<Materi> materiList; // Ubah menjadi public atau tetap private dengan getter
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(int position);
        void onDeleteClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public MateriAdapter(Context context, List<Materi> materiList) {
        this.context = context;
        this.materiList = materiList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_materi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Materi materi = materiList.get(position);
        holder.tvNamaPelajaran.setText(materi.getNamaPelajaran());
        holder.tvJudulMateri.setText(materi.getJudulMateri());
        holder.tvGuruPengajar.setText("Guru: " + materi.getGuruPengajar());
        holder.tvDeadline.setText("Deadline: " + materi.getDeadline());
    }

    @Override
    public int getItemCount() {
        return materiList.size();
    }

    // TAMBAHKAN method ini - ini yang hilang
    public Materi getItemAtPosition(int position) {
        if (position >= 0 && position < materiList.size()) {
            return materiList.get(position);
        }
        return null;
    }

    public void updateList(List<Materi> newList) {
        materiList = newList;
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNamaPelajaran, tvJudulMateri, tvGuruPengajar, tvDeadline;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaPelajaran = itemView.findViewById(R.id.tvNamaPelajaran);
            tvJudulMateri = itemView.findViewById(R.id.tvJudulMateri);
            tvGuruPengajar = itemView.findViewById(R.id.tvGuruPengajar);
            tvDeadline = itemView.findViewById(R.id.tvDeadline);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    Materi materi = materiList.get(position);
                    Intent intent = new Intent(context, AddEditMateriActivity.class);
                    intent.putExtra("MATERI_ID", materi.getId());
                    context.startActivity(intent);
                }
            });

            // Pastikan ID button di item_materi.xml sesuai
            itemView.findViewById(R.id.btnEdit).setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onEditClick(position);
                    }
                }
            });

            itemView.findViewById(R.id.btnDelete).setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onDeleteClick(position);
                    }
                }
            });
        }
    }
}