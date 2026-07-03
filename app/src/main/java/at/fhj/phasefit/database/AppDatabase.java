package at.fhj.phasefit.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {PeriodEntry.class, SymptomEntry.class, MoodEntry.class, UserEntry.class, WorkoutSession.class, WorkoutSet.class}, version = 6)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract PeriodDao periodDao();
    public abstract SymptomDao symptomDao();
    public abstract MoodDao moodDao();
    public abstract UserDao userDao();
    public abstract WorkoutSessionDao workoutSessionDao();
    public abstract WorkoutSetDao workoutSetDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "phasefit_database")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}