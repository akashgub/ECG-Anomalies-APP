package com.example.ecganomalies.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "users")
public class UserEntity {

    @PrimaryKey
    @NonNull
    private String uid;

    private String fullName;
    private String email;
    private String phoneNumber;
    private String profileImageUrl;
    private Date createdAt;
    private Date lastLoginAt;

    // New medical profile fields
    private String age;
    private String gender;        // "Male", "Female", "Other"
    private String bloodGroup;    // e.g., "A+", "B+", "AB+", "O+", etc.
    private String bloodPressure; // e.g., "120/80"
    private String allergies;     // free text
    private String conditions;    // free text (chronic conditions)
    private boolean diabetesFlag; // true if diabetic

    public UserEntity() {}


    public UserEntity(@NonNull String uid, String fullName, String email) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.createdAt = new Date();
        this.lastLoginAt = new Date();
    }

    // ========== Existing getters & setters ==========
    @NonNull
    public String getUid() { return uid; }
    public void setUid(@NonNull String uid) { this.uid = uid; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(Date lastLoginAt) { this.lastLoginAt = lastLoginAt; }

    // ========== New medical profile getters & setters ==========
    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getBloodPressure() { return bloodPressure; }
    public void setBloodPressure(String bloodPressure) { this.bloodPressure = bloodPressure; }

    public String getAllergies() { return allergies; }
    public void setAllergies(String allergies) { this.allergies = allergies; }

    public String getConditions() { return conditions; }
    public void setConditions(String conditions) { this.conditions = conditions; }

    public boolean isDiabetesFlag() { return diabetesFlag; }
    public void setDiabetesFlag(boolean diabetesFlag) { this.diabetesFlag = diabetesFlag; }
}