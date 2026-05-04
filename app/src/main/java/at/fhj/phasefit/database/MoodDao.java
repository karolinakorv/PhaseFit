package at.fhj.phasefit.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface MoodDao {
    @Insert
    void insert(MoodEntry entry);

    @Query("SELECT * FROM mood_entries ORDER BY date DESC")
    List<MoodEntry> getAllEntries();
}