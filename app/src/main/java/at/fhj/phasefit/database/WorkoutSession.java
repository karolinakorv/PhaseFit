package at.fhj.phasefit.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "workout_sessions")
public class WorkoutSession {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public long startTime;
    public long endTime;
    public double caloriesBurned;
    public int avgHeartRate;
    public int maxHeartRate;

    public WorkoutSession(String name, long startTime, long endTime, double caloriesBurned, int avgHeartRate, int maxHeartRate) {
        this.name = name;
        this.startTime = startTime;
        this.endTime = endTime;
        this.caloriesBurned = caloriesBurned;
        this.avgHeartRate = avgHeartRate;
        this.maxHeartRate = maxHeartRate;
    }
}
