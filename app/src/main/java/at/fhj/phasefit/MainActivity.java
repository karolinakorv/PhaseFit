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

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.concurrent.TimeUnit;

import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.PeriodEntry;

public class MainActivity extends AppCompatActivity {

    private TextView tvCurrentPhase, tvPhaseDay, tvEnergyLevel, tvReadiness, tvWorkoutRecommendation;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Handle Edge-to-Edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Views
        initViews();
        setSupportActionBar(toolbar);

        // Personalisierte Begrüßung setzen (ohne Emojis)
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        String name = prefs.getString("user_name", "User");
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Hallo " + name);
        }

        MaterialButton btnLogPeriod = findViewById(R.id.btnLogPeriod);
        MaterialButton btnLogSymptoms = findViewById(R.id.btnLogSymptoms);
        MaterialButton btnLogMood = findViewById(R.id.btnLogMood);
        MaterialButton btnViewWorkouts = findViewById(R.id.btnViewInsights);
        
        findViewById(R.id.tvWorkoutRecommendation).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, WorkoutActivity.class));
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        btnLogPeriod.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, PeriodLogActivity.class)));
        btnLogSymptoms.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SymptomsActivity.class)));
        btnLogMood.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, MoodActivity.class)));
        btnViewWorkouts.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, WorkoutActivity.class)));

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_log) {
                startActivity(new Intent(this, PeriodLogActivity.class));
                return true;
            } else if (id == R.id.nav_workouts) {
                startActivity(new Intent(this, WorkoutActivity.class));
                return true;
            } else if (id == R.id.nav_settings) {
                showToast("Profil-Einstellungen");
                return true;
            }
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
        prefs.edit().clear().apply();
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

        if (lastEntry == null) {
            updateDashboard("Unbekannt", 0, "Logge Daten", "Warte auf Input", 
                "Bitte trage deine letzte Periode ein, damit ich deinen Zyklus berechnen kann!");
            return;
        }

        long lastPeriodStart = lastEntry.startDate;
        long diffInMillis = System.currentTimeMillis() - lastPeriodStart;
        long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis);
        
        int cycleDay = (int) (diffInDays % 28) + 1;

        String phase;
        String energy;
        String readiness;
        String recommendation;

        if (cycleDay <= 5) {
            phase = "Menstruation";
            energy = "Niedrig";
            readiness = "Sanftes Training";
            recommendation = "Dein Körper reinigt sich. Gönn dir Ruhe oder sanftes Yoga.";
        } else if (cycleDay <= 13) {
            phase = "Follikelphase";
            energy = "Steigend";
            readiness = "Bereit für Action";
            recommendation = "Dein Östrogen steigt! Perfekt für Krafttraining oder neue Projekte.";
        } else if (cycleDay == 14) {
            phase = "Ovulation";
            energy = "Maximum";
            readiness = "High Performance";
            recommendation = "Du bist am leistungsfähigsten. Zeit für Sprints oder HIIT!";
        } else {
            phase = "Lutealphase";
            energy = "Abnehmend";
            readiness = "Moderates Training";
            recommendation = "Zeit für Ausdauer oder Pilates. Hör auf dein Bauchgefühl.";
        }

        updateDashboard(phase, cycleDay, energy, readiness, recommendation);
    }

    private void updateDashboard(String phase, int day, String energy, String readiness, String recommendation) {
        if (tvCurrentPhase != null) tvCurrentPhase.setText(phase);
        if (tvPhaseDay != null) {
            if (day > 0) tvPhaseDay.setText("Tag " + day + " von 28");
            else tvPhaseDay.setText("Keine Daten");
        }
        if (tvEnergyLevel != null) tvEnergyLevel.setText(energy);
        if (tvReadiness != null) tvReadiness.setText(readiness);
        if (tvWorkoutRecommendation != null) tvWorkoutRecommendation.setText(recommendation);
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
