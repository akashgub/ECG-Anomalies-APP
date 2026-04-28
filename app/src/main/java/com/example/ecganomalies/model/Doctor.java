package com.example.ecganomalies.model;

// Doctor.java
public class Doctor {

    private String doctorName;
    private String specialty;
    private String hospitalName;
    private String location;
    private String contactNumber;
    private String city;
    private double rating;
    private String availability;

    // Constructors
    public Doctor() {}

    public Doctor(String doctorName, String specialty, String hospitalName,
                  String location, String contactNumber, String city) {
        this.doctorName = doctorName;
        this.specialty = specialty;
        this.hospitalName = hospitalName;
        this.location = location;
        this.contactNumber = contactNumber;
        this.city = city;
    }

    // Getters and Setters
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }
}
