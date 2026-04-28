package com.example.ecganomalies.data.local.dao;

// ECGAnalysisDao.java
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.ecgaianalyzer.data.local.entity.ECGAnalysisEntity;
import java.util.List;

@Dao
public interface ECGAnalysisDao {

    @Insert
    long insertAnalysis(ECGAnalysisEntity analysis);

    @Query("SELECT * FROM ecg_analysis WHERE userUid = :userUid ORDER BY timestamp DESC")
    LiveData<List<ECGAnalysisEntity>> getAnalysisByUser(String userUid);

    @Query("SELECT * FROM ecg_analysis ORDER BY timestamp DESC LIMIT 10")
    LiveData<List<ECGAnalysisEntity>> getRecentAnalysis();

    @Query("DELETE FROM ecg_analysis WHERE analysisId = :analysisId")
    void deleteAnalysis(long analysisId);

    @Query("DELETE FROM ecg_analysis")
    void deleteAllAnalysis();
}
