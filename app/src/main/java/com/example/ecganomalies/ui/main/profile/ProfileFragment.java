package com.example.ecganomalies.ui.main.profile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.bumptech.glide.Glide;
import com.example.ecganomalies.R;
import com.example.ecganomalies.data.local.entity.ECGAnalysisEntity;
import com.example.ecganomalies.data.local.entity.UserEntity;
import com.example.ecganomalies.data.repository.AuthRepository;
import com.example.ecganomalies.data.repository.ECGAnalysisRepository;
import com.example.ecganomalies.databinding.FragmentProfileBinding;
import com.example.ecganomalies.ui.auth.LoginActivity;
import com.example.ecganomalies.util.LocaleHelper;
import com.example.ecganomalies.util.PdfGenerator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private ProfileViewModel viewModel;
    private AuthRepository authRepository;
    private ECGAnalysisRepository analysisRepository;
    private String uid;
    private boolean medicalProfileExpanded = false;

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
        authRepository = AuthRepository.getInstance(requireContext());
        analysisRepository = ECGAnalysisRepository.getInstance(requireContext());

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            uid = currentUser.getUid();
            binding.tvFullName.setText(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "User");
            binding.tvEmail.setText(currentUser.getEmail());
            if (currentUser.getPhotoUrl() != null) {
                Glide.with(this).load(currentUser.getPhotoUrl()).into(binding.ivProfilePic);
            }
            loadUserData();
            observeLatestAnalysis();
        }

        setupSpinners();
        setupListeners();
    }

    private void loadUserData() {
        viewModel.getUserData(uid).observe(getViewLifecycleOwner(), userEntity -> {
            if (userEntity != null) {
                binding.tvFullName.setText(userEntity.getFullName());
                binding.tvEmail.setText(userEntity.getEmail());
                if (userEntity.getPhoneNumber() != null && !userEntity.getPhoneNumber().isEmpty()) {
                    binding.tvPhone.setText(userEntity.getPhoneNumber());
                } else {
                    binding.tvPhone.setText("N/A");
                }
                if (userEntity.getCreatedAt() != null) {
                    String formatted = new SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                            .format(userEntity.getCreatedAt());
                    binding.tvMemberSince.setText("Member since: " + formatted);
                }

                // Fill medical fields (editable)
                binding.etPhone.setText(userEntity.getPhoneNumber());
                binding.etAge.setText(userEntity.getAge());
                setGenderSpinner(userEntity.getGender());
                setBloodGroupSpinner(userEntity.getBloodGroup());
                binding.etBloodPressure.setText(userEntity.getBloodPressure());
                binding.etAllergies.setText(userEntity.getAllergies());
                binding.etConditions.setText(userEntity.getConditions());
                binding.cbDiabetes.setChecked(userEntity.isDiabetesFlag());
            }
        });
    }

    private void setGenderSpinner(String gender) {
        if (gender != null) {
            String[] genders = getResources().getStringArray(R.array.gender_options);
            for (int i = 0; i < genders.length; i++) {
                if (genders[i].equalsIgnoreCase(gender)) {
                    binding.spinnerGender.setSelection(i);
                    break;
                }
            }
        }
    }

    private void setBloodGroupSpinner(String bloodGroup) {
        if (bloodGroup != null) {
            String[] groups = getResources().getStringArray(R.array.blood_group_options);
            for (int i = 0; i < groups.length; i++) {
                if (groups[i].equalsIgnoreCase(bloodGroup)) {
                    binding.spinnerBloodGroup.setSelection(i);
                    break;
                }
            }
        }
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.gender_options, android.R.layout.simple_spinner_item);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerGender.setAdapter(genderAdapter);

        ArrayAdapter<CharSequence> bloodAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.blood_group_options, android.R.layout.simple_spinner_item);
        bloodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerBloodGroup.setAdapter(bloodAdapter);
    }

    private void setupListeners() {
        // Expand/collapse medical profile
        binding.headerMedicalProfile.setOnClickListener(v -> {
            medicalProfileExpanded = !medicalProfileExpanded;
            if (medicalProfileExpanded) {
                binding.contentMedicalProfile.setVisibility(View.VISIBLE);
                binding.ivExpandMedicalProfile.setImageResource(R.drawable.ic_expand_less);
            } else {
                binding.contentMedicalProfile.setVisibility(View.GONE);
                binding.ivExpandMedicalProfile.setImageResource(R.drawable.ic_expand_more);
            }
        });

        // Save medical profile
        binding.btnSaveMedical.setOnClickListener(v -> saveMedicalProfile());

        // Language toggle
        binding.btnLanguage.setOnClickListener(v -> {
            String currentLang = LocaleHelper.getLanguage(requireContext());
            if ("en".equals(currentLang)) {
                LocaleHelper.setLocale(requireContext(), "bn");
            } else {
                LocaleHelper.setLocale(requireContext(), "en");
            }
            requireActivity().recreate();
        });

        // Download report button
        binding.btnDownloadReport.setOnClickListener(v -> generateAndShareReport());

        // Logout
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

    private void saveMedicalProfile() {
        String phone = binding.etPhone.getText().toString().trim();
        if (phone.length() != 11) {
            Toast.makeText(requireContext(), "Phone number must be 11 digits", Toast.LENGTH_SHORT).show();
            return;
        }

        String age = binding.etAge.getText().toString().trim();
        String gender = binding.spinnerGender.getSelectedItem().toString();
        String bloodGroup = binding.spinnerBloodGroup.getSelectedItem().toString();
        String bloodPressure = binding.etBloodPressure.getText().toString().trim();
        String allergies = binding.etAllergies.getText().toString().trim();
        String conditions = binding.etConditions.getText().toString().trim();
        boolean diabetes = binding.cbDiabetes.isChecked();

        UserEntity updatedUser = new UserEntity(uid,
                binding.tvFullName.getText().toString(),
                binding.tvEmail.getText().toString());
        updatedUser.setPhoneNumber(phone);
        updatedUser.setAge(age);
        updatedUser.setGender(gender);
        updatedUser.setBloodGroup(bloodGroup);
        updatedUser.setBloodPressure(bloodPressure);
        updatedUser.setAllergies(allergies);
        updatedUser.setConditions(conditions);
        updatedUser.setDiabetesFlag(diabetes);

        authRepository.updateUserProfile(updatedUser);
        binding.tvPhone.setText(phone);
        Toast.makeText(requireContext(), "Medical profile saved", Toast.LENGTH_SHORT).show();
    }

    private void observeLatestAnalysis() {
        analysisRepository.getAnalysisHistory(uid).observe(getViewLifecycleOwner(), analyses -> {
            if (analyses != null && !analyses.isEmpty()) {
                ECGAnalysisEntity latest = analyses.get(0); // first is most recent (ORDER BY timestamp DESC)
                binding.btnDownloadReport.setEnabled(isMedicalProfileComplete());
                binding.btnDownloadReport.setTag(latest); // store for later use
            } else {
                binding.btnDownloadReport.setEnabled(false);
                binding.btnDownloadReport.setTag(null);
            }
        });
    }

    private boolean isMedicalProfileComplete() {
        // Check that phone is set (11 digits) and age/gender/bloodGroup are not empty
        String phone = binding.etPhone.getText().toString().trim();
        String age = binding.etAge.getText().toString().trim();
        String gender = binding.spinnerGender.getSelectedItem().toString();
        String bloodGroup = binding.spinnerBloodGroup.getSelectedItem().toString();
        return phone.length() == 11 && !age.isEmpty() && !gender.isEmpty() && !bloodGroup.isEmpty();
    }

    private void generateAndShareReport() {
        Object tag = binding.btnDownloadReport.getTag();
        if (!(tag instanceof ECGAnalysisEntity)) {
            Toast.makeText(requireContext(), "No analysis available", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isMedicalProfileComplete()) {
            Toast.makeText(requireContext(), "Please complete your medical profile first", Toast.LENGTH_SHORT).show();
            return;
        }

        ECGAnalysisEntity analysis = (ECGAnalysisEntity) tag;
        // Fetch fresh UserEntity (just in case)
        UserEntity user = buildUserFromFields();
        if (user == null) {
            Toast.makeText(requireContext(), "User data missing", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File pdfFile = PdfGenerator.generateReport(requireContext(), analysis, user);
            sharePdf(pdfFile);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(requireContext(), "Failed to generate PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private UserEntity buildUserFromFields() {
        String phone = binding.etPhone.getText().toString().trim();
        String age = binding.etAge.getText().toString().trim();
        String gender = binding.spinnerGender.getSelectedItem().toString();
        String bloodGroup = binding.spinnerBloodGroup.getSelectedItem().toString();
        String bloodPressure = binding.etBloodPressure.getText().toString().trim();
        String allergies = binding.etAllergies.getText().toString().trim();
        String conditions = binding.etConditions.getText().toString().trim();
        boolean diabetes = binding.cbDiabetes.isChecked();

        UserEntity user = new UserEntity(uid,
                binding.tvFullName.getText().toString(),
                binding.tvEmail.getText().toString());
        user.setPhoneNumber(phone);
        user.setAge(age);
        user.setGender(gender);
        user.setBloodGroup(bloodGroup);
        user.setBloodPressure(bloodPressure);
        user.setAllergies(allergies);
        user.setConditions(conditions);
        user.setDiabetesFlag(diabetes);
        return user;
    }

    private void sharePdf(File pdfFile) {
        Uri uri = FileProvider.getUriForFile(requireContext(),
                requireContext().getPackageName() + ".fileprovider", pdfFile);

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("application/pdf");
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(shareIntent, "Share PDF Report"));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}