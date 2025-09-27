package com.example.bantuyaallah.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.bantuyaallah.R;
import com.example.bantuyaallah.model.CatatanGuru;
import java.util.List;

public class CatatanGuruAdapter extends RecyclerView.Adapter<CatatanGuruAdapter.ViewHolder> {
    private Context context;
    private List<CatatanGuru> catatanList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(int position);
        void onDeleteClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public CatatanGuruAdapter(Context context, List<CatatanGuru> catatanList) {
        this.context = context;
        this.catatanList = catatanList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_catatan_guru, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CatatanGuru catatan = catatanList.get(position);
        holder.tvCatatan.setText(catatan.getCatatan());

        if (catatan.getKomentarKelas() != null && !catatan.getKomentarKelas().isEmpty()) {
            holder.tvKomentarKelas.setText("Komentar: " + catatan.getKomentarKelas());
            holder.tvKomentarKelas.setVisibility(View.VISIBLE);
        } else {
            holder.tvKomentarKelas.setVisibility(View.GONE);
        }

        if (catatan.getTimestamp() != null) {
            holder.tvTimestamp.setText("Waktu: " + catatan.getTimestamp());
        } else {
            holder.tvTimestamp.setText("Waktu: -");
        }
    }

    @Override
    public int getItemCount() {
        return catatanList.size();
    }

    public CatatanGuru getItemAtPosition(int position) {
        if (position >= 0 && position < catatanList.size()) {
            return catatanList.get(position);
        }
        return null;
    }

    public void updateList(List<CatatanGuru> newList) {
        catatanList = newList;
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCatatan, tvKomentarKelas, tvTimestamp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCatatan = itemView.findViewById(R.id.tvCatatan);
            tvKomentarKelas = itemView.findViewById(R.id.tvKomentarKelas);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);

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