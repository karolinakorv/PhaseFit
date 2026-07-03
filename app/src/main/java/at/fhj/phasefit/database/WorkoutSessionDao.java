package at.fhj.phasefit.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface WorkoutSessionDao {
    @Insert
    long insert(WorkoutSession session);

    @Query("SELECT * FROM workout_sessions ORDER BY startTime DESC")
    List<WorkoutSession> getAllSessions();

    @Delete
    void delete(WorkoutSession session);
}
