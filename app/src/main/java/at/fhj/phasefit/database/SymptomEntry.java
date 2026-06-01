package at.fhj.phasefit.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "symptom_entries")
public class SymptomEntry {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public long date;
    public String symptomName;
    public int painLevel;

    public SymptomEntry(long date, String symptomName, int painLevel) {
        this.date = date;
        this.symptomName = symptomName;
        this.painLevel = painLevel;
    }
}