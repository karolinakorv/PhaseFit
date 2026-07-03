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

public class MainActivity extends AppCompatActivity {

    private TextView tvCurrentPhase, tvPhaseDay, tvEnergyLevel, tvReadiness, tvWorkoutRecommendation, tvBestWorkout;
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
            getSupportActionBar().setTitle("Hallo " + name);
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
        tvCurrentPhase = findViewById(R.id.tvCurrentPhase);
        tvPhaseDay = findViewById(R.id.tvPhaseDay);
        tvEnergyLevel = findViewById(R.id.tvEnergyLevel);
        tvReadiness = findViewById(R.id.tvReadiness);
        tvWorkoutRecommendation = findViewById(R.id.tvWorkoutRecommendation);
        tvBestWorkout = findViewById(R.id.tvBestWorkout);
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
        
        // Load pain and last mood
        int painLevel = prefs.getInt("current_pain_level", 0);
        List<MoodEntry> moods = db.moodDao().getAllEntries();
        String lastMood = moods.isEmpty() ? "" : moods.get(0).moodName;

        if (lastEntry == null) {
            updateDashboard("Unbekannt", 0, "Logge Daten", "Warte auf Input", 
                "Bitte trage deine letzte Periode ein, damit ich deinen Zyklus berechnen kann!", "N/A");
            return;
        }

        long lastPeriodStart = lastEntry.startDate;
        long diffInMillis = System.currentTimeMillis() - lastPeriodStart;
        long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis);
        int cycleDay = (int) (diffInDays % 28) + 1;

        String phase, energy, readiness, recommendation, bestWorkout;

        // Default Phase Logic
        if (cycleDay <= 5) {
            phase = "Menstruation"; energy = "Niedrig"; readiness = "Sanftes Training";
            recommendation = "Dein Körper reinigt sich. Gönn dir Ruhe oder sanftes Yoga.";
            bestWorkout = "Yoga & Stretching";
        } else if (cycleDay <= 13) {
            phase = "Follikelphase"; energy = "Steigend"; readiness = "Action-Ready";
            recommendation = "Dein Östrogen steigt! Perfekt für Krafttraining.";
            bestWorkout = "Krafttraining & HIIT";
        } else if (cycleDay == 14) {
            phase = "Ovulation"; energy = "Maximum"; readiness = "High Performance";
            recommendation = "Du bist am leistungsfähigsten. Zeit für Sprints!";
            bestWorkout = "Sprints & Kraftsport";
        } else {
            phase = "Lutealphase"; energy = "Abnehmend"; readiness = "Moderates Training";
            recommendation = "Hör auf dein Bauchgefühl. Zeit für Pilates.";
            bestWorkout = "Pilates & Flow-Yoga";
        }

        // Load Fitbit details
        float fitbitSleep = prefs.getFloat("fitbit_sleep_hours", 0.0f);
        long fitbitSteps = prefs.getLong("fitbit_steps", 0L);
        int fitbitHeartRate = prefs.getInt("fitbit_heart_rate", 0);

        // Logic Override for Mood, Pain and Fitbit Sleep
        if (painLevel > 5) {
            readiness = "Erholung";
            recommendation = "Schmerzlevel " + painLevel + "/10: Heute bitte relaxen. Dein Körper braucht Ruhe. Ein gemütlicher Spaziergang ist okay, aber kein hartes Workout!";
        } else if (lastMood.equalsIgnoreCase("Müde")) {
            readiness = "Regeneration";
            recommendation = "Du fühlst dich müde. Mach heute nur einen gemütlichen Spaziergang und entspann dich.";
        } else if (fitbitSleep > 0.0f && fitbitSleep < 6.0f) {
            readiness = "Regeneration (Schlafmangel)";
            recommendation = String.format(Locale.getDefault(),
                "Du hast letzte Nacht nur %.1f Stunden geschlafen. Mache heute ein regeneratives Training (z.B. Stretching oder Gehen).",
                fitbitSleep);
        }

        updateDashboard(phase, cycleDay, energy, readiness, recommendation, bestWorkout);
    }

    private void updateDashboard(String phase, int day, String energy, String readiness, String recommendation, String bestWorkout) {
        if (tvCurrentPhase != null) tvCurrentPhase.setText(phase);
        if (tvPhaseDay != null) tvPhaseDay.setText(day > 0 ? "Tag " + day + " von 28" : "Keine Daten");
        if (tvEnergyLevel != null) tvEnergyLevel.setText(energy);
        if (tvReadiness != null) tvReadiness.setText(readiness);
        if (tvWorkoutRecommendation != null) tvWorkoutRecommendation.setText(recommendation);
        if (tvBestWorkout != null) tvBestWorkout.setText(bestWorkout);
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}