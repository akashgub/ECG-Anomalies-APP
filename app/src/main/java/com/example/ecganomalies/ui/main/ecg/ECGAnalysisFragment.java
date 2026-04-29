package com.example.ecganomalies.ui.main.ecg;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bumptech.glide.Glide;
import com.example.ecganomalies.R;
import com.example.ecganomalies.databinding.FragmentEcgAnalysisBinding;
import com.example.ecganomalies.model.ECGAnalysisResult;
import com.example.ecganomalies.util.NetworkUtils;
import com.google.firebase.auth.FirebaseAuth;

public class ECGAnalysisFragment extends Fragment {

    private FragmentEcgAnalysisBinding binding;
    private ECGAnalysisViewModel viewModel;
    private Uri selectedImageUri = null;

    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        Glide.with(requireContext())
                                .load(selectedImageUri)
                                .into(binding.ivEcgPreview);
                    }
                }
            });

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    Glide.with(requireContext())
                            .load(uri)
                            .into(binding.ivEcgPreview);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEcgAnalysisBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ECGAnalysisViewModel.class);

        setupClickListeners();
        observeResults();
    }

    private void setupClickListeners() {
        binding.btnCamera.setOnClickListener(v -> {
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (cameraIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
                cameraLauncher.launch(cameraIntent);
            } else {
                Toast.makeText(requireContext(), "No camera app found", Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnGallery.setOnClickListener(v -> galleryLauncher.launch("image/*"));

        binding.btnAnalyze.setOnClickListener(v -> {
            if (selectedImageUri == null) {
                Toast.makeText(requireContext(), "Please select an ECG image first", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!NetworkUtils.isNetworkAvailable()) {
                Toast.makeText(requireContext(), "No internet connection", Toast.LENGTH_SHORT).show();
                return;
            }
            String userUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            viewModel.analyzeECG(selectedImageUri, userUid);
        });

        binding.btnFindDoctors.setOnClickListener(v -> {
            // Navigate to medical finder
            // Using NavController if using Navigation component; for simplicity we can switch tab programmatically
            // This is a placeholder; implement your own navigation logic
            Toast.makeText(requireContext(), "Navigating to Find Doctors...", Toast.LENGTH_SHORT).show();
        });

        binding.btnRetry.setOnClickListener(v -> {
            binding.cardResult.setVisibility(View.GONE);
            binding.ivEcgPreview.setImageResource(R.drawable.ic_add_photo);
            selectedImageUri = null;
        });
    }

    private void observeResults() {
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null) {
                binding.loadingAnimation.setVisibility(isLoading ? View.VISIBLE : View.GONE);
                binding.btnAnalyze.setEnabled(!isLoading);
                binding.btnAnalyze.setText(isLoading ? "Analyzing..." : "Analyze Now");
            }
        });

        viewModel.getAnalysisResult().observe(getViewLifecycleOwner(), result -> {
            if (result != null && result.isSuccessful()) {
                displayResult(result);
            }
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void displayResult(ECGAnalysisResult result) {
        binding.cardResult.setVisibility(View.VISIBLE);

        // Set category and color
        String prediction = result.getPrediction();
        binding.tvResultCategory.setText(prediction);

        int iconRes;
        switch (prediction.toLowerCase()) {
            case "normal":
                iconRes = R.drawable.ic_check_circle;
                break;
            case "arrhythmia":
                iconRes = R.drawable.ic_warning;
                break;
            case "ischemia":
                iconRes = R.drawable.ic_alert;
                break;
            default:
                iconRes = R.drawable.ic_info;
        }
        binding.ivResultIcon.setImageResource(iconRes);

        // Confidence
        binding.tvConfidence.setText(String.format("Confidence: %.1f%%", result.getConfidenceScore() * 100));

        // Detailed
        binding.tvDetailedAnalysis.setText(result.getDetailedAnalysis() != null ?
                result.getDetailedAnalysis() : "No additional details available.");

        // Show/hide Find Doctors
        binding.btnFindDoctors.setVisibility(result.isAnomalyDetected() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
