package at.fhj.phasefit;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.MoodEntry;

public class MoodActivity extends AppCompatActivity {

    private String selectedMoodEmoji = "";
    private String selectedMoodName = "";
    private View selectedMoodView = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood);

        setupMoodSelection();

        findViewById(R.id.btnSaveMood).setOnClickListener(v -> saveMood());
        findViewById(R.id.btnBackMood).setOnClickListener(v -> finish());
    }

    private void setupMoodSelection() {
        int[] moodIds = {R.id.moodHappy, R.id.moodNeutral, R.id.moodSad, R.id.moodAngry, R.id.moodTired, R.id.moodLoved};
        
        for (int id : moodIds) {
            View moodView = findViewById(id);
            moodView.setOnClickListener(v -> {
                if (selectedMoodView != null) {
                    selectedMoodView.setSelected(false);
                }
                
                v.setSelected(true);
                selectedMoodView = v;
                
                // Extract emoji and name from children
                LinearLayout layout = (LinearLayout) v;
                TextView emojiTv = (TextView) layout.getChildAt(0);
                TextView nameTv = (TextView) layout.getChildAt(1);
                
                selectedMoodEmoji = emojiTv.getText().toString();
                selectedMoodName = nameTv.getText().toString();
            });
        }
    }

    private void saveMood() {
        if (selectedMoodEmoji.isEmpty()) {
            Toast.makeText(this, "Bitte wähle eine Stimmung aus!", Toast.LENGTH_SHORT).show();
            return;
        }

        AppDatabase db = AppDatabase.getInstance(this);
        db.moodDao().insert(new MoodEntry(System.currentTimeMillis(), selectedMoodEmoji, selectedMoodName));

        Toast.makeText(this, "Stimmung gespeichert! " + selectedMoodEmoji, Toast.LENGTH_SHORT).show();
        finish();
    }
}