package com.example.ecganomalies.ui.main.medical;

// MedicalFinderViewModel.java
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.ecganomalies.data.repository.MedicalFinderRepository;
import com.example.ecganomalies.model.Doctor;
import java.util.List;

public class MedicalFinderViewModel extends AndroidViewModel {

    private final MedicalFinderRepository medicalFinderRepository;
    private final MutableLiveData<List<Doctor>> doctors = new MutableLiveData<>();
    private final MutableLiveData<List<String>> cities = new MutableLiveData<>();
    private final MutableLiveData<String> selectedCity = new MutableLiveData<>();

    public MedicalFinderViewModel(@NonNull Application application) {
        super(application);
        medicalFinderRepository = MedicalFinderRepository.getInstance();

        // Load cities
        cities.setValue(medicalFinderRepository.getAvailableCities());

        // Default city
        selectedCity.setValue("Dhaka");
        loadDoctorsByCity("Dhaka");
    }

    public void selectCity(String city) {
        selectedCity.setValue(city);
        loadDoctorsByCity(city);
    }

    private void loadDoctorsByCity(String city) {
        List<Doctor> doctorList = medicalFinderRepository.getDoctorsByCity(city);
        doctors.setValue(doctorList);
    }

    public LiveData<List<Doctor>> getDoctors() { return doctors; }
    public LiveData<List<String>> getCities() { return cities; }
    public LiveData<String> getSelectedCity() { return selectedCity; }
}