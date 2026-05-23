package com.example.studyschedule.adapter;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studyschedule.AddScheduleActivity;
import com.example.studyschedule.database.AppDatabase;
import com.example.studyschedule.databinding.ItemScheduleBinding;
import com.example.studyschedule.model.Schedule;

import java.util.List;
import java.util.concurrent.Executors;

public class ScheduleAdapter
        extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {

    private final List<Schedule> schedules;

    public ScheduleAdapter(List<Schedule> schedules) {
        this.schedules = schedules;
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        ItemScheduleBinding binding =
                ItemScheduleBinding.inflate(
                        LayoutInflater.from(parent.getContext()),
                        parent,
                        false
                );

        return new ScheduleViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ScheduleViewHolder holder,
            int position
    ) {
        Schedule schedule = schedules.get(position);

        holder.binding.tvSubject.setText(schedule.getSubject());
        holder.binding.tvRoom.setText(schedule.getRoom());
        holder.binding.tvDay.setText(schedule.getDay());
        holder.binding.tvTime.setText(schedule.getTime());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), AddScheduleActivity.class);
            intent.putExtra("mode", "edit");
            intent.putExtra("id", schedule.getId());
            intent.putExtra("subject", schedule.getSubject());
            intent.putExtra("room", schedule.getRoom());
            intent.putExtra("day", schedule.getDay());
            intent.putExtra("time", schedule.getTime());
            v.getContext().startActivity(intent);
        });

        holder.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Xóa lịch học")
                    .setMessage("Bạn có muốn xóa lịch học này?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            AppDatabase
                                    .getInstance(v.getContext())
                                    .scheduleDao()
                                    .delete(schedule);

                            schedules.remove(position);

                            ((Activity) v.getContext())
                                    .runOnUiThread(this::notifyDataSetChanged);
                        });
                    })
                    .setNegativeButton("Hủy", null)
                    .show();

            return true;
        });
    }

    @Override
    public int getItemCount() {
        return schedules.size();
    }

    public static class ScheduleViewHolder
            extends RecyclerView.ViewHolder {

        ItemScheduleBinding binding;

        public ScheduleViewHolder(ItemScheduleBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}