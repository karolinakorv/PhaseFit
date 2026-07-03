package at.fhj.phasefit.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface WorkoutSetDao {
    @Insert
    void insert(WorkoutSet set);

    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY id ASC")
    List<WorkoutSet> getSetsForSession(int sessionId);

    @Query("DELETE FROM workout_sets WHERE sessionId = :sessionId")
    void deleteSetsForSession(int sessionId);
}
