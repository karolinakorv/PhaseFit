package at.fhj.phasefit.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "workout_sets")
public class WorkoutSet {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int sessionId; // Verknüpfung zur WorkoutSession
    public String exerciseName;
    public double weight;
    public int reps;
    public int setIndex;

    public WorkoutSet(int sessionId, String exerciseName, double weight, int reps, int setIndex) {
        this.sessionId = sessionId;
        this.exerciseName = exerciseName;
        this.weight = weight;
        this.reps = reps;
        this.setIndex = setIndex;
    }
}
