package at.fhj.phasefit.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "symptom_entries")
public class SymptomEntry {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public long date;
    public String symptomName;

    public SymptomEntry(long date, String symptomName) {
        this.date = date;
        this.symptomName = symptomName;
    }
}