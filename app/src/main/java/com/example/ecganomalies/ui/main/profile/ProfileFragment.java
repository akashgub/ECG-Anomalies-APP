package com.example.ecganomalies.ui.main.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.bumptech.glide.Glide;
import com.example.ecganomalies.databinding.FragmentProfileBinding;
import com.example.ecganomalies.ui.auth.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private ProfileViewModel viewModel;
    private String uid;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            uid = currentUser.getUid();
            // Show basic info immediately
            binding.tvFullName.setText(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "User");
            binding.tvEmail.setText(currentUser.getEmail());
            if (currentUser.getPhotoUrl() != null) {
                Glide.with(this).load(currentUser.getPhotoUrl()).into(binding.ivProfilePic);
            }
            loadUserData();
        }

        setupListeners();
    }

    private void loadUserData() {
        viewModel.getUserData(uid).observe(getViewLifecycleOwner(), userEntity -> {
            if (userEntity != null) {
                binding.tvFullName.setText(userEntity.getFullName());
                binding.tvEmail.setText(userEntity.getEmail());
                if (userEntity.getPhoneNumber() != null && !userEntity.getPhoneNumber().isEmpty()) {
                    binding.tvPhone.setText(userEntity.getPhoneNumber());
                }
                if (userEntity.getCreatedAt() != null) {
                    String formatted = new SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                            .format(userEntity.getCreatedAt());
                    binding.tvMemberSince.setText("Member since: " + formatted);
                }
            }
        });
    }

    private void setupListeners() {
        binding.btnLogout.setOnClickListener(v -> {
            viewModel.logout();
            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });

        binding.btnEditProfile.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Edit profile coming soon", Toast.LENGTH_SHORT).show());

        binding.btnPrivacy.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Privacy settings coming soon", Toast.LENGTH_SHORT).show());

        binding.btnAbout.setOnClickListener(v ->
                Toast.makeText(requireContext(), "About ECG AI Analyzer v1.0", Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}