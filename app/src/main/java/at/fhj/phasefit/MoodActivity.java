package at.fhj.phasefit;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.MoodEntry;
import com.google.android.material.appbar.MaterialToolbar;

public class MoodActivity extends BaseActivity {

    private String selectedMoodEmoji = "";
    private String selectedMoodName = "";
    private View selectedMoodView = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood);

        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        MaterialToolbar toolbar = findViewById(R.id.toolbarMood);
        if (toolbar != null) {
            toolbar.setTitle(isEn ? "How do you feel?" : "Wie fühlst du dich?");
        }

        TextView tvHeader = findViewById(R.id.tvSelectMoodHeader);
        if (tvHeader != null) {
            tvHeader.setText(isEn ? "Choose your mood" : "Wähle deine Stimmung");
        }

        com.google.android.material.button.MaterialButton btnSave = findViewById(R.id.btnSaveMood);
        if (btnSave != null) {
            btnSave.setText(isEn ? "Save Mood" : "Stimmung speichern");
        }

        com.google.android.material.button.MaterialButton btnBack = findViewById(R.id.btnBackMood);
        if (btnBack != null) {
            btnBack.setText(isEn ? "Back" : "Zurück");
        }

        setupMoodSelection();

        findViewById(R.id.btnSaveMood).setOnClickListener(v -> saveMood());
        findViewById(R.id.btnBackMood).setOnClickListener(v -> finish());
    }

    private void setupMoodSelection() {
        int[] moodIds = {R.id.moodHappy, R.id.moodNeutral, R.id.moodSad, R.id.moodAngry, R.id.moodTired, R.id.moodLoved};
        String[] originalGermanMoods = {"Glücklich", "Neutral", "Traurig", "Gereizt", "Müde", "Weinend"};
        
        for (int i = 0; i < moodIds.length; i++) {
            int id = moodIds[i];
            String originalName = originalGermanMoods[i];
            View moodView = findViewById(id);
            
            // Translate the text inside each mood button dynamically
            LinearLayout layout = (LinearLayout) moodView;
            View secondChild = layout.getChildAt(1);
            if (secondChild instanceof TextView) {
                TextView tv = (TextView) secondChild;
                tv.setText(Localizer.get(this, originalName));
            }
            
            moodView.setOnClickListener(v -> {
                if (selectedMoodView != null) {
                    selectedMoodView.setSelected(false);
                }
                
                v.setSelected(true);
                selectedMoodView = v;
                
                selectedMoodEmoji = v.getTag() != null ? v.getTag().toString() : "";
                selectedMoodName = originalName; // Always save German name in database for logic compatibility
            });
        }
    }

    private void saveMood() {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        if (selectedMoodEmoji.isEmpty()) {
            Toast.makeText(this, isEn ? "Please select a mood!" : "Bitte wähle eine Stimmung aus!", Toast.LENGTH_SHORT).show();
            return;
        }

        AppDatabase db = AppDatabase.getInstance(this);
        db.moodDao().insert(new MoodEntry(System.currentTimeMillis(), selectedMoodEmoji, selectedMoodName));

        Toast.makeText(this, (isEn ? "Mood saved! " : "Stimmung gespeichert! ") + selectedMoodEmoji, Toast.LENGTH_SHORT).show();
        finish();
    }
}