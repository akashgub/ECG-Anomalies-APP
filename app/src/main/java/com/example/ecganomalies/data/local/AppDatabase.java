// AppDatabase.java
package com.example.ecganomalies.data.local;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import com.ecgaianalyzer.data.local.dao.UserDao;
import com.ecgaianalyzer.data.local.dao.ECGAnalysisDao;
import com.ecgaianalyzer.data.local.entity.UserEntity;
import com.ecgaianalyzer.data.local.entity.ECGAnalysisEntity;

@Database(
        entities = {
                UserEntity.class,
                ECGAnalysisEntity.class
        },
        version = 1,
        exportSchema = false
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract UserDao userDao();
    public abstract ECGAnalysisDao ecgAnalysisDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "ecg_analyzer_db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}