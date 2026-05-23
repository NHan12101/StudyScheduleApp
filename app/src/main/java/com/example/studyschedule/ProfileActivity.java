package com.example.studyschedule;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studyschedule.databinding.ActivityProfileBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            binding.tvName.setText(user.getDisplayName());
            binding.tvEmail.setText(user.getEmail());
        }

        binding.btnBack.setOnClickListener(v -> finish());
    }
}