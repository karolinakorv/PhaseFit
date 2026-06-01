package at.fhj.phasefit.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(UserEntry user);

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    UserEntry getUserProfile();
}