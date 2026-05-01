package com.example.ecganomalies.ui.main.medical;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.ecganomalies.data.repository.MedicalFinderRepository;
import com.example.ecganomalies.model.Doctor;
import java.util.List;

public class MedicalFinderViewModel extends AndroidViewModel {

    private final MedicalFinderRepository repository;
    private final MutableLiveData<List<Doctor>> doctors = new MutableLiveData<>();
    private final MutableLiveData<List<String>> cities = new MutableLiveData<>();

    public MedicalFinderViewModel(@NonNull Application application) {
        super(application);
        repository = MedicalFinderRepository.getInstance();

        // Load available cities
        cities.setValue(repository.getAvailableCities());

        // Load doctors for default city
        loadDoctorsByCity("Dhaka");
    }

    public void selectCity(String city) {
        loadDoctorsByCity(city);
    }

    private void loadDoctorsByCity(String city) {
        List<Doctor> doctorList = repository.getDoctorsByCity(city);
        doctors.setValue(doctorList);
    }

    public LiveData<List<Doctor>> getDoctors() { return doctors; }
    public LiveData<List<String>> getCities() { return cities; }
}