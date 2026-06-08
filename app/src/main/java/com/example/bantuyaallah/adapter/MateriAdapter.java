package com.example.bantuyaallah.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.bantuyaallah.R;
import com.example.bantuyaallah.model.Materi;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MateriAdapter extends RecyclerView.Adapter<MateriAdapter.ViewHolder> {
    private Context context;
    private List<Materi> materiList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(int position);
        void onDeleteClick(int position);
        void onDoneToggle(int position, boolean isChecked);
        void onItemClick(int position);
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
        holder.tvHalaman.setText("Halaman: " + (materi.getHalaman() != null && !materi.getHalaman().isEmpty() ? materi.getHalaman() : "-"));
        holder.tvDeadline.setText("Deadline: " + materi.getDeadline());

        // Set Jenis Tugas
        String jenis = materi.getJenisTugas() != null && !materi.getJenisTugas().isEmpty() ? materi.getJenisTugas() : "Tugas";
        holder.badgeJenisTugas.setText(jenis);

        // Set Kelompok/Individu Badge - FIXED
        if (materi.getIsKelompok() == 1) {
            holder.badgeKelompok.setText("Kelompok");
            holder.badgeKelompok.setBackgroundResource(R.drawable.bg_badge_kelompok_highlight);
            holder.badgeKelompok.setTextColor(context.getResources().getColor(R.color.white));
            holder.tvAnggotaKelompok.setVisibility(View.VISIBLE);
            holder.tvAnggotaKelompok.setText("Anggota: " + (materi.getAnggotaKelompok() != null && !materi.getAnggotaKelompok().isEmpty() ? materi.getAnggotaKelompok() : "-"));
        } else {
            holder.badgeKelompok.setText("Individu");
            holder.badgeKelompok.setBackgroundResource(R.drawable.bg_badge_kelompok);
            holder.badgeKelompok.setTextColor(context.getResources().getColor(R.color.text_dark));
            holder.tvAnggotaKelompok.setVisibility(View.GONE);
        }

        // Set status checkbox
        holder.cbDone.setOnCheckedChangeListener(null); // Clear listener first to avoid trigger during binding
        holder.cbDone.setChecked(materi.getStatusSelesai() == 1);

        // Dynamic styling depending on completed state
        if (materi.getStatusSelesai() == 1) {
            holder.cardView.setCardBackgroundColor(context.getResources().getColor(R.color.card_bg_done));
            holder.btnEdit.setVisibility(View.GONE); // Cannot edit completed tasks
            holder.tvCountdown.setText("Selesai 🎉");
            holder.tvCountdown.setTextColor(context.getResources().getColor(R.color.green_dark));
        } else {
            holder.cardView.setCardBackgroundColor(context.getResources().getColor(R.color.card_bg_white));
            holder.btnEdit.setVisibility(View.VISIBLE);
            // Calculate countdown
            setDeadlineCountdown(holder.tvCountdown, materi.getDeadline());
        }

        // Re-set check listener
        holder.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onDoneToggle(pos, isChecked);
                }
            }
        });
    }

    private void setDeadlineCountdown(TextView tvCountdown, String deadlineStr) {
        if (deadlineStr == null || deadlineStr.isEmpty()) {
            tvCountdown.setText("-");
            tvCountdown.setTextColor(context.getResources().getColor(R.color.text_dark));
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            Date deadlineDate = sdf.parse(deadlineStr);
            if (deadlineDate == null) return;

            // Clear time part for accurate date difference
            Calendar calDead = Calendar.getInstance();
            calDead.setTime(deadlineDate);
            calDead.set(Calendar.HOUR_OF_DAY, 0);
            calDead.set(Calendar.MINUTE, 0);
            calDead.set(Calendar.SECOND, 0);
            calDead.set(Calendar.MILLISECOND, 0);

            Calendar calCurrent = Calendar.getInstance();
            calCurrent.set(Calendar.HOUR_OF_DAY, 0);
            calCurrent.set(Calendar.MINUTE, 0);
            calCurrent.set(Calendar.SECOND, 0);
            calCurrent.set(Calendar.MILLISECOND, 0);

            long diffInMillis = calDead.getTimeInMillis() - calCurrent.getTimeInMillis();
            long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis);

            if (diffInDays < 0) {
                tvCountdown.setText("Terlambat " + Math.abs(diffInDays) + " hari ⚠️");
                tvCountdown.setTextColor(context.getResources().getColor(R.color.maroon_primary));
            } else if (diffInDays == 0) {
                tvCountdown.setText("Hari ini! 🔥");
                tvCountdown.setTextColor(context.getResources().getColor(R.color.maroon_light));
            } else if (diffInDays == 1) {
                tvCountdown.setText("Besok ⏳");
                tvCountdown.setTextColor(context.getResources().getColor(R.color.maroon_light));
            } else {
                tvCountdown.setText(diffInDays + " hari lagi");
                tvCountdown.setTextColor(context.getResources().getColor(R.color.green_dark));
            }
        } catch (ParseException e) {
            tvCountdown.setText("Format deadline salah");
            tvCountdown.setTextColor(context.getResources().getColor(R.color.maroon_primary));
        }
    }

    @Override
    public int getItemCount() {
        return materiList.size();
    }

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
        TextView tvNamaPelajaran, tvJudulMateri, tvGuruPengajar, tvHalaman, tvDeadline, tvCountdown, tvAnggotaKelompok;
        TextView badgeJenisTugas, badgeKelompok;
        CheckBox cbDone;
        ImageButton btnEdit, btnDelete;
        CardView cardView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            tvNamaPelajaran = itemView.findViewById(R.id.tvNamaPelajaran);
            tvJudulMateri = itemView.findViewById(R.id.tvJudulMateri);
            tvGuruPengajar = itemView.findViewById(R.id.tvGuruPengajar);
            tvHalaman = itemView.findViewById(R.id.tvHalaman);
            tvDeadline = itemView.findViewById(R.id.tvDeadline);
            tvCountdown = itemView.findViewById(R.id.tvCountdown);
            tvAnggotaKelompok = itemView.findViewById(R.id.tvAnggotaKelompok);
            badgeJenisTugas = itemView.findViewById(R.id.badgeJenisTugas);
            badgeKelompok = itemView.findViewById(R.id.badgeKelompok);
            cbDone = itemView.findViewById(R.id.cbDone);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onItemClick(position);
                }
            });

            btnEdit.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onEditClick(position);
                }
            });

            btnDelete.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onDeleteClick(position);
                }
            });
        }
    }
}