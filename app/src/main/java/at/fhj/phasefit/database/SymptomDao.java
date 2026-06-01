package at.fhj.phasefit.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface SymptomDao {
    @Insert
    void insert(SymptomEntry entry);

    @Query("SELECT * FROM symptom_entries ORDER BY date DESC")
    List<SymptomEntry> getAllEntries();

    @Query("SELECT painLevel FROM symptom_entries ORDER BY date DESC LIMIT 1")
    int getLatestPainLevel();
}