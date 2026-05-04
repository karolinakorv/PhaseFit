package at.fhj.phasefit.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface PeriodDao {
    @Insert
    void insert(PeriodEntry entry);

    @Update
    void update(PeriodEntry entry);

    @Delete
    void delete(PeriodEntry entry);

    @Query("SELECT * FROM period_entries ORDER BY startDate DESC")
    List<PeriodEntry> getAllEntries();

    @Query("SELECT * FROM period_entries ORDER BY startDate DESC LIMIT 1")
    PeriodEntry getLastEntry();
}