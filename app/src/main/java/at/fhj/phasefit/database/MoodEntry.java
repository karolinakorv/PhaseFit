package at.fhj.phasefit.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "mood_entries")
public class MoodEntry {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public long date;
    public String moodEmoji;
    public String moodName;

    public MoodEntry(long date, String moodEmoji, String moodName) {
        this.date = date;
        this.moodEmoji = moodEmoji;
        this.moodName = moodName;
    }
}