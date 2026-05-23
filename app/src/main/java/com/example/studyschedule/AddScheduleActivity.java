package com.example.studyschedule;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studyschedule.database.AppDatabase;
import com.example.studyschedule.databinding.ActivityAddScheduleBinding;
import com.example.studyschedule.model.Schedule;

import java.util.concurrent.Executors;

public class AddScheduleActivity extends AppCompatActivity {

    private ActivityAddScheduleBinding binding;
    private AppDatabase db;

    private boolean isEditMode = false;
    private int scheduleId = -1;

    private final String[] days = {
            "Thứ 2", "Thứ 3", "Thứ 4",
            "Thứ 5", "Thứ 6", "Thứ 7", "Chủ nhật"
    };

    private final String[] times = {
            "07:00 - 09:00",
            "09:00 - 11:00",
            "13:00 - 15:00",
            "15:00 - 17:00",
            "18:00 - 20:00"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityAddScheduleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);

        setupSpinners();
        checkEditMode();

        binding.btnSave.setOnClickListener(v -> saveSchedule());
    }

    private void setupSpinners() {
        ArrayAdapter<String> dayAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                days
        );

        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                times
        );

        binding.spinnerDay.setAdapter(dayAdapter);
        binding.spinnerTime.setAdapter(timeAdapter);
    }

    private void checkEditMode() {
        String mode = getIntent().getStringExtra("mode");

        if ("edit".equals(mode)) {
            isEditMode = true;

            scheduleId = getIntent().getIntExtra("id", -1);

            binding.edtSubject.setText(getIntent().getStringExtra("subject"));
            binding.edtRoom.setText(getIntent().getStringExtra("room"));

            setSpinnerSelection(
                    binding.spinnerDay,
                    days,
                    getIntent().getStringExtra("day")
            );

            setSpinnerSelection(
                    binding.spinnerTime,
                    times,
                    getIntent().getStringExtra("time")
            );

            binding.btnSave.setText("Cập nhật lịch học");
        }
    }

    private void saveSchedule() {
        String subject = binding.edtSubject.getText().toString().trim();
        String room = binding.edtRoom.getText().toString().trim();
        String day = binding.spinnerDay.getSelectedItem().toString();
        String time = binding.spinnerTime.getSelectedItem().toString();

        if (subject.isEmpty() || room.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            Schedule schedule = new Schedule(subject, room, day, time);

            if (isEditMode) {
                schedule.setId(scheduleId);
                db.scheduleDao().update(schedule);
            } else {
                db.scheduleDao().insert(schedule);
            }

            runOnUiThread(() -> {
                Toast.makeText(
                        this,
                        isEditMode ? "Đã cập nhật lịch học" : "Đã lưu lịch học",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            });
        });
    }

    private void setSpinnerSelection(
            Spinner spinner,
            String[] data,
            String value
    ) {
        for (int i = 0; i < data.length; i++) {
            if (data[i].equals(value)) {
                spinner.setSelection(i);
                return;
            }
        }
    }
}