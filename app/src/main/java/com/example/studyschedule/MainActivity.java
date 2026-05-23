package com.example.studyschedule;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studyschedule.adapter.ScheduleAdapter;
import com.example.studyschedule.database.AppDatabase;
import com.example.studyschedule.databinding.ActivityMainBinding;
import com.example.studyschedule.model.Schedule;
import com.google.firebase.auth.FirebaseAuth;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;

import java.util.List;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AppDatabase db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);
        auth = FirebaseAuth.getInstance();

        binding.rvSchedules.setLayoutManager(new LinearLayoutManager(this));

        binding.btnAdd.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddScheduleActivity.class))
        );

        binding.btnLogout.setOnClickListener(v -> logoutGoogle());

        binding.btnProfile.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ProfileActivity.class))
        );

        loadSchedules();
    }

    private void logoutGoogle() {
        auth.signOut();

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(
                GoogleSignInOptions.DEFAULT_SIGN_IN
        )
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        GoogleSignInClient googleSignInClient =
                GoogleSignIn.getClient(MainActivity.this, gso);

        googleSignInClient.revokeAccess().addOnCompleteListener(task -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadSchedules() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Schedule> schedules = db.scheduleDao().getAllSchedules();

            runOnUiThread(() -> {
                ScheduleAdapter adapter = new ScheduleAdapter(schedules);
                binding.rvSchedules.setAdapter(adapter);
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSchedules();
    }
}