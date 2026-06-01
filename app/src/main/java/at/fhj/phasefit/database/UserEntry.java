package at.fhj.phasefit.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_profile")
public class UserEntry {
    @PrimaryKey
    public int id = 1; // Only one user profile exists
    
    public String name;
    public int age;
    public float height;
    public float weight;
    public String activityLevel;

    public UserEntry(String name, int age, float height, float weight, String activityLevel) {
        this.name = name;
        this.age = age;
        this.height = height;
        this.weight = weight;
        this.activityLevel = activityLevel;
    }
}