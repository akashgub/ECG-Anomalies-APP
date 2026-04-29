package com.example.ecganomalies.ui.main.medical;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.ecganomalies.databinding.FragmentMedicalFinderBinding;
import java.util.List;

public class MedicalFinderFragment extends Fragment {

    private FragmentMedicalFinderBinding binding;
    private MedicalFinderViewModel viewModel;
    private DoctorAdapter doctorAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMedicalFinderBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(MedicalFinderViewModel.class);

        setupSpinner();
        setupRecyclerView();
        observeViewModel();
    }

    private void setupSpinner() {
        viewModel.getCities().observe(getViewLifecycleOwner(), cities -> {
            if (cities != null) {
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_dropdown_item,
                        cities
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinnerCity.setAdapter(adapter);
                binding.spinnerCity.setSelection(0);
            }
        });

        binding.spinnerCity.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String city = (String) parent.getItemAtPosition(position);
                viewModel.selectCity(city);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void setupRecyclerView() {
        doctorAdapter = new DoctorAdapter(requireContext());
        binding.rvDoctors.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvDoctors.setAdapter(doctorAdapter);
    }

    private void observeViewModel() {
        viewModel.getDoctors().observe(getViewLifecycleOwner(), doctors -> {
            if (doctors != null) {
                doctorAdapter.setDoctors(doctors);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}