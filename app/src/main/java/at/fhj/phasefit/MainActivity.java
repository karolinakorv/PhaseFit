package at.fhj.phasefit;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.activity.result.ActivityResultLauncher;
import androidx.health.connect.client.PermissionController;
import java.util.Set;
import java.util.Locale;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.concurrent.TimeUnit;

import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.MoodEntry;
import at.fhj.phasefit.database.PeriodEntry;

public class MainActivity extends BaseActivity {

    private TextView tvCurrentPhaseLabel, tvCurrentPhase, tvPhaseDay, tvEnergyLevel, tvReadiness, tvWorkoutRecommendation, tvBestWorkout;
    private TextView tvEnergyLabel, tvStatusLabel, tvRecommendationLabel, tvBestWorkoutLabel, tvQuickLogLabel;
    private MaterialButton btnLogPeriod, btnLogSymptoms, btnLogMood, btnViewInsights;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setSupportActionBar(toolbar);

        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        String name = prefs.getString("user_name", "User");
        if (getSupportActionBar() != null) {
            String hello = prefs.getString("app_language", "de").equals("en") ? "Hello " : "Hallo ";
            getSupportActionBar().setTitle(hello + name + "!");
        }

        findViewById(R.id.btnLogPeriod).setOnClickListener(v -> startActivity(new Intent(this, PeriodLogActivity.class)));
        findViewById(R.id.btnLogSymptoms).setOnClickListener(v -> startActivity(new Intent(this, SymptomsActivity.class)));
        findViewById(R.id.btnLogMood).setOnClickListener(v -> startActivity(new Intent(this, MoodActivity.class)));
        findViewById(R.id.btnViewInsights).setOnClickListener(v -> startActivity(new Intent(this, WorkoutActivity.class)));
        
        findViewById(R.id.tvWorkoutRecommendation).setOnClickListener(v -> startActivity(new Intent(this, WorkoutActivity.class)));

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return true;
            if (id == R.id.nav_log) { startActivity(new Intent(this, PeriodLogActivity.class)); return true; }
            if (id == R.id.nav_workouts) { startActivity(new Intent(this, WorkoutActivity.class)); return true; }
            if (id == R.id.nav_settings) { startActivity(new Intent(this, SettingsActivity.class)); return true; }
            return false;
        });

        calculateAndDisplayPhase();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvCurrentPhaseLabel = findViewById(R.id.tvCurrentPhaseLabel);
        tvCurrentPhase = findViewById(R.id.tvCurrentPhase);
        tvPhaseDay = findViewById(R.id.tvPhaseDay);
        tvEnergyLevel = findViewById(R.id.tvEnergyLevel);
        tvReadiness = findViewById(R.id.tvReadiness);
        tvWorkoutRecommendation = findViewById(R.id.tvWorkoutRecommendation);
        tvBestWorkout = findViewById(R.id.tvBestWorkout);

        tvEnergyLabel = findViewById(R.id.tvEnergyLabel);
        tvStatusLabel = findViewById(R.id.tvStatusLabel);
        tvRecommendationLabel = findViewById(R.id.tvRecommendationLabel);
        tvBestWorkoutLabel = findViewById(R.id.tvBestWorkoutLabel);
        tvQuickLogLabel = findViewById(R.id.tvQuickLogLabel);

        btnLogPeriod = findViewById(R.id.btnLogPeriod);
        btnLogSymptoms = findViewById(R.id.btnLogSymptoms);
        btnLogMood = findViewById(R.id.btnLogMood);
        btnViewInsights = findViewById(R.id.btnViewInsights);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        // We only reset the onboarding status but keep the user data for comparison in OnboardingActivity
        prefs.edit().putBoolean("onboarding_complete", false).apply();
        startActivity(new Intent(this, OnboardingActivity.class));
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        calculateAndDisplayPhase();
    }

    private void calculateAndDisplayPhase() {
        AppDatabase db = AppDatabase.getInstance(this);
        PeriodEntry lastEntry = db.periodDao().getLastEntry();
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);

        String lang = prefs.getString("app_language", "de");
        boolean isEn = lang.equals("en");

        // Load pain and last mood
        int painLevel = prefs.getInt("current_pain_level", 0);
        List<MoodEntry> moods = db.moodDao().getAllEntries();
        String lastMood = moods.isEmpty() ? "" : moods.get(0).moodName;

        if (lastEntry == null) {
            String uPhase = isEn ? "Unknown" : "Unbekannt";
            String uEnergy = isEn ? "Log Data" : "Logge Daten";
            String uReadiness = isEn ? "Waiting for Input" : "Warte auf Input";
            String uRec = isEn ? "Please enter your last period so I can calculate your cycle!" : "Bitte trage deine letzte Periode ein, damit ich deinen Zyklus berechnen kann!";
            updateDashboard(uPhase, 0, uEnergy, uReadiness, uRec, "N/A");
            return;
        }

        long lastPeriodStart = lastEntry.startDate;
        long diffInMillis = System.currentTimeMillis() - lastPeriodStart;
        long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis);
        int cycleDay = (int) (diffInDays % 28) + 1;

        String phase, energy, readiness, recommendation, bestWorkout;

        // Default Phase Logic
        if (cycleDay <= 5) {
            phase = isEn ? "Menstruation" : "Menstruation";
            energy = isEn ? "Low" : "Niedrig";
            readiness = isEn ? "Gentle Training" : "Sanftes Training";
            recommendation = isEn ? "Your body is clearing itself. Treat yourself to rest or gentle yoga." : "Dein Körper reinigt sich. Gönn dir Ruhe oder sanftes Yoga.";
            bestWorkout = isEn ? "Yoga & Stretching" : "Yoga & Stretching";
        } else if (cycleDay <= 13) {
            phase = isEn ? "Follicular Phase" : "Follikelphase";
            energy = isEn ? "Rising" : "Steigend";
            readiness = isEn ? "Action-Ready" : "Action-Ready";
            recommendation = isEn ? "Your estrogen is rising! Perfect for strength training." : "Dein Östrogen steigt! Perfekt für Krafttraining.";
            bestWorkout = isEn ? "Strength & HIIT" : "Krafttraining & HIIT";
        } else if (cycleDay == 14) {
            phase = isEn ? "Ovulation" : "Ovulation";
            energy = isEn ? "Maximum" : "Maximum";
            readiness = isEn ? "High Performance" : "High Performance";
            recommendation = isEn ? "You are at your peak performance. Time for sprints!" : "Du bist am leistungsfähigsten. Zeit für Sprints!";
            bestWorkout = isEn ? "Sprints & Strength Training" : "Sprints & Kraftsport";
        } else {
            phase = isEn ? "Luteal Phase" : "Lutealphase";
            energy = isEn ? "Decreasing" : "Abnehmend";
            readiness = isEn ? "Moderate Training" : "Moderates Training";
            recommendation = isEn ? "Listen to your body. Time for pilates." : "Hör auf dein Bauchgefühl. Zeit für Pilates.";
            bestWorkout = isEn ? "Pilates & Flow Yoga" : "Pilates & Flow-Yoga";
        }

        // Load Fitbit details
        float fitbitSleep = prefs.getFloat("fitbit_sleep_hours", 0.0f);
        long fitbitSteps = prefs.getLong("fitbit_steps", 0L);
        int fitbitHeartRate = prefs.getInt("fitbit_heart_rate", 0);

        // Logic Override for Mood, Pain and Fitbit Sleep
        if (painLevel > 5) {
            readiness = isEn ? "Recovery" : "Erholung";
            recommendation = isEn 
                ? "Pain level " + painLevel + "/10: Please relax today. Your body needs rest. A leisurely walk is okay, but no hard workout!" 
                : "Schmerzlevel " + painLevel + "/10: Heute bitte relaxen. Dein Körper braucht Ruhe. Ein gemütlicher Spaziergang ist okay, aber kein hartes Workout!";
        } else if (lastMood.equalsIgnoreCase("Müde")) {
            readiness = isEn ? "Regeneration" : "Regeneration";
            recommendation = isEn 
                ? "You feel tired. Just take a leisurely walk today and relax." 
                : "Du fühlst dich müde. Mach heute nur einen gemütlichen Spaziergang und entspann dich.";
        } else if (fitbitSleep > 0.0f && fitbitSleep < 6.0f) {
            readiness = isEn ? "Regeneration (Sleep Deprived)" : "Regeneration (Schlafmangel)";
            recommendation = isEn
                ? String.format(Locale.getDefault(), "You only slept %.1f hours last night. Do a regenerative workout today (e.g. stretching or walking).", fitbitSleep)
                : String.format(Locale.getDefault(), "Du hast letzte Nacht nur %.1f Stunden geschlafen. Mache heute ein regeneratives Training (z.B. Stretching oder Gehen).", fitbitSleep);
        }

        updateDashboard(phase, cycleDay, energy, readiness, recommendation, bestWorkout);
    }

    private void updateDashboard(String phase, int day, String energy, String readiness, String recommendation, String bestWorkout) {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        if (tvCurrentPhaseLabel != null) tvCurrentPhaseLabel.setText(Localizer.get(this, "Aktuelle Phase"));
        if (tvCurrentPhase != null) tvCurrentPhase.setText(phase);
        if (tvPhaseDay != null) {
            String dayText = isEn ? "Day " + day + " of 28" : "Tag " + day + " von 28";
            tvPhaseDay.setText(day > 0 ? dayText : (isEn ? "No data" : "Keine Daten"));
        }
        if (tvEnergyLevel != null) tvEnergyLevel.setText(energy);
        if (tvReadiness != null) tvReadiness.setText(readiness);
        if (tvWorkoutRecommendation != null) tvWorkoutRecommendation.setText(recommendation);
        if (tvBestWorkout != null) tvBestWorkout.setText(bestWorkout);

        if (tvEnergyLabel != null) tvEnergyLabel.setText(Localizer.get(this, "Energie"));
        if (tvStatusLabel != null) tvStatusLabel.setText(Localizer.get(this, "Status"));
        if (tvRecommendationLabel != null) tvRecommendationLabel.setText(Localizer.get(this, "Empfehlung des Tages"));
        if (tvBestWorkoutLabel != null) tvBestWorkoutLabel.setText(Localizer.get(this, "Bestes Workout für diese Phase:"));
        if (tvQuickLogLabel != null) tvQuickLogLabel.setText(Localizer.get(this, "Quick Log"));

        if (btnLogPeriod != null) btnLogPeriod.setText(Localizer.get(this, "Periode"));
        if (btnLogSymptoms != null) btnLogSymptoms.setText(Localizer.get(this, "Symptome"));
        if (btnLogMood != null) btnLogMood.setText(Localizer.get(this, "Stimmung"));
        if (btnViewInsights != null) btnViewInsights.setText(Localizer.get(this, "Workouts"));
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}