package com.example.ecganomalies.ui.main.education;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.ecganomalies.R;
import com.example.ecganomalies.databinding.FragmentEducationBinding;

public class EducationFragment extends Fragment {

    private FragmentEducationBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEducationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupExpandable(binding.headerPWave, binding.contentPWave, binding.ivExpandPWave);
        setupExpandable(binding.headerQRS, binding.contentQRS, binding.ivExpandQRS);
        setupExpandable(binding.headerTWave, binding.contentTWave, binding.ivExpandTWave);
    }

    private void setupExpandable(View header, View content, ImageView indicator) {
        header.setOnClickListener(v -> {
            boolean expanded = content.getVisibility() == View.VISIBLE;
            if (expanded) {
                content.setVisibility(View.GONE);
                indicator.setImageResource(R.drawable.ic_expand_more);
            } else {
                content.setVisibility(View.VISIBLE);
                indicator.setImageResource(R.drawable.ic_expand_less);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}