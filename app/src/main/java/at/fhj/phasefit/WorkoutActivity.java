package at.fhj.phasefit;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.concurrent.TimeUnit;
import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.MoodEntry;
import at.fhj.phasefit.database.PeriodEntry;

public class WorkoutActivity extends AppCompatActivity {

    private String currentPhase = "Unbekannt";
    private String selectedDevice = ""; // handy, watch
    private String selectedLocation = ""; // inside, outside, gym
    private LinearLayout llWorkoutList;
    private TextView tvRecommendationHeader, tvPhaseInfo, tvLocationHeader;
    private LinearLayout llLocationToggle;
    private int painLevel = 0;
    private String lastMood = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        MaterialToolbar toolbar = findViewById(R.id.toolbarWorkout);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        tvPhaseInfo = findViewById(R.id.tvPhaseInfo);
        llWorkoutList = findViewById(R.id.llWorkoutList);
        tvRecommendationHeader = findViewById(R.id.tvRecommendationHeader);
        tvLocationHeader = findViewById(R.id.tvLocationHeader);
        llLocationToggle = findViewById(R.id.llLocationToggle);

        calculateCurrentPhase();
        loadMoodAndPain();

        findViewById(R.id.btnHandy).setOnClickListener(v -> { selectedDevice = "handy"; showLocationToggles(); });
        findViewById(R.id.btnWatch).setOnClickListener(v -> { selectedDevice = "watch"; showLocationToggles(); });
        findViewById(R.id.btnInside).setOnClickListener(v -> { selectedLocation = "inside"; updateWorkoutList(); });
        findViewById(R.id.btnOutside).setOnClickListener(v -> { selectedLocation = "outside"; updateWorkoutList(); });
        findViewById(R.id.btnGym).setOnClickListener(v -> { selectedLocation = "gym"; updateWorkoutList(); });

        findViewById(R.id.btnStartLiveWorkout).setOnClickListener(v -> {
            startActivity(new Intent(this, LiveWorkoutActivity.class));
        });

        findViewById(R.id.btnBackWorkout).setOnClickListener(v -> finish());
    }

    private void loadMoodAndPain() {
        AppDatabase db = AppDatabase.getInstance(this);
        
        // Load latest pain level from Room
        painLevel = db.symptomDao().getLatestPainLevel();
        
        // Load latest mood from Room
        List<MoodEntry> moods = db.moodDao().getAllEntries();
        if (!moods.isEmpty()) {
            lastMood = moods.get(0).moodName;
        }
    }

    private void calculateCurrentPhase() {
        AppDatabase db = AppDatabase.getInstance(this);
        PeriodEntry lastEntry = db.periodDao().getLastEntry();

        if (lastEntry == null) {
            currentPhase = "Unbekannt";
            tvPhaseInfo.setText("Aktuelle Phase: Unbekannt (Bitte Periode loggen)");
            return;
        }

        long lastPeriodStart = lastEntry.startDate;
        long diffInMillis = System.currentTimeMillis() - lastPeriodStart;
        long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis);
        int cycleDay = (int) (diffInDays % 28) + 1;

        if (cycleDay <= 5) currentPhase = "Menstruation";
        else if (cycleDay <= 13) currentPhase = "Follikelphase";
        else if (cycleDay == 14) currentPhase = "Ovulation";
        else currentPhase = "Lutealphase";

        tvPhaseInfo.setText("Aktuelle Phase: " + currentPhase);
    }

    private void showLocationToggles() {
        tvLocationHeader.setVisibility(View.VISIBLE);
        llLocationToggle.setVisibility(View.VISIBLE);
        llWorkoutList.removeAllViews();
        tvRecommendationHeader.setVisibility(View.GONE);
    }

    private void updateWorkoutList() {
        llWorkoutList.removeAllViews();
        tvRecommendationHeader.setVisibility(View.VISIBLE);
        
        LayoutInflater inflater = LayoutInflater.from(this);

        // Add Warning Hint if Pain is high or Mood is tired
        if (painLevel > 5 || lastMood.equalsIgnoreCase("Müde")) {
            View hintView = inflater.inflate(R.layout.item_workout_card, llWorkoutList, false);
            TextView nameTv = hintView.findViewById(R.id.tvWorkoutName);
            TextView detailTv = hintView.findViewById(R.id.tvWorkoutDetail);
            ImageView iconIv = hintView.findViewById(R.id.ivWorkoutIcon);

            hintView.setBackgroundTintList(android.content.res.ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(this, R.color.baby_pink)));
            nameTv.setText("Wichtiger Hinweis");
            nameTv.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.white));
            detailTv.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.white));
            iconIv.setColorFilter(androidx.core.content.ContextCompat.getColor(this, R.color.white));
            
            if (painLevel > 5) {
                detailTv.setText("Aufgrund deiner Schmerzen (" + painLevel + "/10) solltest du heute lieber pausieren oder nur ganz sanfte Bewegungen machen.");
            } else {
                detailTv.setText("Du fühlst dich müde. Hör auf deinen Körper und mach heute eher ein Regenerations-Training.");
            }
            llWorkoutList.addView(hintView);
        }

        String[] workouts = new String[]{};
        
        // Normal Logic (Always show phase-based workouts now)
        if (currentPhase.equals("Menstruation")) {
            if (selectedDevice.equals("watch")) {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Yoga-Flows", "Stretching-Routinen", "Leichter Unterarmstütz (Plank)", "Bear Crawl"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Leichtes Schwimmen", "Gemütliches Spazierengehen"};
                else workouts = new String[]{"Leichtes Radfahren", "Mobilitätsübungen"};
            } else {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Beckenheben", "Wandsitzen", "Leichte Crunches"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Flottes Gehen / Walking"};
                else workouts = new String[]{"Gehen auf Laufband (Steigung)", "Step-Ups (niedrige Box)"};
            }
        } else if (currentPhase.equals("Follikelphase")) {
            if (selectedDevice.equals("watch")) {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Liegestütze", "Dips", "Bergsteiger"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Seilspringen", "Inline-Skaten"};
                else workouts = new String[]{"Latzug", "Vorgebeugtes Rudern", "Bizepscurls", "Trizepsdrücken"};
            } else {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Kniebeugen", "Hampelmann", "Klappmesser"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Ausdauerlauf / Joggen", "Radfahren"};
                else workouts = new String[]{"Tiefe Ausfallschritte", "Wadenheben", "Box-Step-Ups"};
            }
        } else if (currentPhase.equals("Ovulation")) {
            if (selectedDevice.equals("watch")) {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Burpees", "Diamond Push-Ups", "Klimmzüge"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Sprints", "Intervallläufe", "Schnelles Schwimmen"};
                else workouts = new String[]{"Schweres Kreuzheben", "Schweres Bankdrücken", "Schulterdrücken", "Kettlebell-Schwung"};
            } else {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Russischer Twist (schnell)", "Schattenboxen", "Fahrrad-Crunches"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Trailrunning", "Treppensprints"};
                else workouts = new String[]{"Explosive Jump-Squats", "Bulgarische Kniebeugen"};
            }
        } else { // Lutealphase
            if (selectedDevice.equals("watch")) {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Seitstütz", "Rückenstrecker", "Superman"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Moderates Joggen", "Wandern"};
                else workouts = new String[]{"Rudergerät", "Crosstrainer", "Einarmiges Rudern", "Face Pulls"};
            } else {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Seitliche Ausfallschritte", "Sit-Ups", "Kniehebelauf"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Zügiges Walken", "Moderates Radfahren"};
                else workouts = new String[]{"Stairmaster", "Sumo-Kniebeugen"};
            }
        }

        for (String workout : workouts) {
            View card = inflater.inflate(R.layout.item_workout_card, llWorkoutList, false);
            TextView nameTv = card.findViewById(R.id.tvWorkoutName);
            TextView detailTv = card.findViewById(R.id.tvWorkoutDetail);
            ImageView iconIv = card.findViewById(R.id.ivWorkoutIcon);

            nameTv.setText(workout);
            detailTv.setText("Kontrollierte Ausführung");
            setWorkoutIcon(iconIv, workout);
            llWorkoutList.addView(card);
        }
    }

    private void setWorkoutIcon(ImageView iv, String name) {
        String lower = name.toLowerCase();
        if (lower.contains("yoga") || lower.contains("stretch")) iv.setImageResource(android.R.drawable.ic_menu_compass);
        else if (lower.contains("geh") || lower.contains("walk") || lower.contains("jog") || lower.contains("lauf")) iv.setImageResource(android.R.drawable.ic_menu_mylocation);
        else if (lower.contains("kraft") || lower.contains("hantel") || lower.contains("push")) iv.setImageResource(android.R.drawable.ic_menu_manage);
        else iv.setImageResource(android.R.drawable.ic_menu_directions);
    }
}