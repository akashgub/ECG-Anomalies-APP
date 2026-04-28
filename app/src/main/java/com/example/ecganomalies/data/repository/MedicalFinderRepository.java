package com.example.ecganomalies.data.repository;


// MedicalFinderRepository.java

import android.content.Context;
import com.example.ecganomalies.model.Doctor;
import java.util.ArrayList;
import java.util.List;

public class MedicalFinderRepository {

    private static MedicalFinderRepository instance;

    private MedicalFinderRepository() {}

    public static synchronized MedicalFinderRepository getInstance() {
        if (instance == null) {
            instance = new MedicalFinderRepository();
        }
        return instance;
    }

    public List<Doctor> getDoctorsByCity(String city) {
        List<Doctor> allDoctors = getAllDoctors();
        List<Doctor> filteredDoctors = new ArrayList<>();

        for (Doctor doctor : allDoctors) {
            if (doctor.getCity().equalsIgnoreCase(city)) {
                filteredDoctors.add(doctor);
            }
        }

        return filteredDoctors;
    }

    public List<String> getAvailableCities() {
        List<String> cities = new ArrayList<>();
        cities.add("Dhaka");
        cities.add("Chittagong");
        cities.add("Sylhet");
        cities.add("Khulna");
        cities.add("Rajshahi");
        return cities;
    }

    private List<Doctor> getAllDoctors() {
        List<Doctor> doctors = new ArrayList<>();

        // Dhaka Doctors
        doctors.add(new Doctor(
                "Dr. Md. Abdul Kader",
                "Cardiologist",
                "National Heart Foundation Hospital & Research Institute",
                "Plot 7/2, Section 2, Mirpur, Dhaka",
                "+880-2-8012345",
                "Dhaka"
        ));

        doctors.add(new Doctor(
                "Dr. Khaleda Islam",
                "Cardiac Electrophysiologist",
                "United Hospital Limited",
                "Plot 15, Road 71, Gulshan, Dhaka",
                "+880-2-8836000",
                "Dhaka"
        ));

        doctors.add(new Doctor(
                "Dr. Syed Ali Ahsan",
                "Interventional Cardiologist",
                "Bangabandhu Sheikh Mujib Medical University (BSMMU)",
                "Shahbagh, Dhaka",
                "+880-2-9661051",
                "Dhaka"
        ));

        doctors.add(new Doctor(
                "Dr. Md. Atahar Ali",
                "Cardiologist",
                "Ibrahim Cardiac Hospital & Research Institute",
                "122, Kazi Nazrul Islam Avenue, Shahbagh, Dhaka",
                "+880-2-9676783",
                "Dhaka"
        ));

        // Chittagong Doctors
        doctors.add(new Doctor(
                "Dr. Md. Nurul Islam",
                "Cardiologist",
                "Chittagong Medical College Hospital",
                "Chawkbazar, Chittagong",
                "+880-31-612345",
                "Chittagong"
        ));

        doctors.add(new Doctor(
                "Dr. Tania Sultana",
                "Cardiac Surgeon",
                "Parkview Hospital",
                "94/103, Katalganj, Panchlaish, Chittagong",
                "+880-31-653789",
                "Chittagong"
        ));

        // Sylhet Doctors
        doctors.add(new Doctor(
                "Dr. Iqbal Ahmed",
                "Cardiologist",
                "Sylhet MAG Osmani Medical College Hospital",
                "Medical College Road, Sylhet",
                "+880-821-712345",
                "Sylhet"
        ));

        doctors.add(new Doctor(
                "Dr. Fahmida Akhter",
                "Pediatric Cardiologist",
                "Jalalabad Ragib-Rabeya Medical College",
                "Pathantula, Sylhet",
                "+880-821-725678",
                "Sylhet"
        ));

        // Khulna Doctors
        doctors.add(new Doctor(
                "Dr. Md. Rezaul Karim",
                "Cardiologist",
                "Khulna Medical College Hospital",
                "Boyra, Khulna",
                "+880-41-722345",
                "Khulna"
        ));

        doctors.add(new Doctor(
                "Dr. Nargis Sultana",
                "Cardiac Electrophysiologist",
                "Khulna City Medical College Hospital",
                "25/26, KDA Avenue, Khulna",
                "+880-41-723456",
                "Khulna"
        ));

        // Rajshahi Doctors
        doctors.add(new Doctor(
                "Dr. Md. Abdul Matin",
                "Cardiologist",
                "Rajshahi Medical College Hospital",
                "Laxmipur, Rajshahi",
                "+880-721-772345",
                "Rajshahi"
        ));

        doctors.add(new Doctor(
                "Dr. Momena Khatun",
                "Cardiac Surgeon",
                "Rajshahi Diabetic Association General Hospital",
                "Laxmipur, Rajshahi",
                "+880-721-773456",
                "Rajshahi"
        ));

        return doctors;
    }
}