package at.fhj.phasefit.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "period_entries")
public class PeriodEntry {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public long startDate;
    public long endDate;

    public PeriodEntry(long startDate, long endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }
}