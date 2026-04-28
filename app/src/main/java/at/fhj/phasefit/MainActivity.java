package at.fhj.phasefit;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    private TextView tvCurrentPhase, tvPhaseDay, tvEnergyLevel, tvReadiness, tvWorkoutRecommendation;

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
        tvCurrentPhase = findViewById(R.id.tvCurrentPhase);
        tvPhaseDay = findViewById(R.id.tvPhaseDay);
        tvEnergyLevel = findViewById(R.id.tvEnergyLevel);
        tvReadiness = findViewById(R.id.tvReadiness);
        tvWorkoutRecommendation = findViewById(R.id.tvWorkoutRecommendation);

        MaterialButton btnLogPeriod = findViewById(R.id.btnLogPeriod);
        MaterialButton btnLogSymptoms = findViewById(R.id.btnLogSymptoms);
        MaterialButton btnLogMood = findViewById(R.id.btnLogMood);
        MaterialButton btnViewInsights = findViewById(R.id.btnViewInsights);
        
        // Let's add the workout button link
        findViewById(R.id.tvWorkoutRecommendation).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, WorkoutActivity.class));
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        // Set Up Click Listeners
        btnLogPeriod.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, PeriodLogActivity.class)));
        btnLogSymptoms.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SymptomsActivity.class)));
        btnLogMood.setOnClickListener(v -> showToast("Stimmungs-Check kommt bald ✨"));
        btnViewInsights.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, WorkoutActivity.class)));

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_log) {
                startActivity(new Intent(this, SymptomsActivity.class));
                return true;
            } else if (id == R.id.nav_insights) {
                startActivity(new Intent(this, WorkoutActivity.class));
                return true;
            } else if (id == R.id.nav_settings) {
                showToast("Profil-Einstellungen");
                return true;
            }
            return false;
        });

        // Mock Initial Data
        updateDashboard("Follikelphase", 8, "Hoch ✨", "Bereit für HIIT", 
            "In der Follikelphase steigt dein Östrogenspiegel. Perfekt für kraftvolles Training wie HIIT oder Kraftsport! (Klicke hier für Details)");
    }

    private void updateDashboard(String phase, int day, String energy, String readiness, String recommendation) {
        if (tvCurrentPhase != null) tvCurrentPhase.setText(phase);
        if (tvPhaseDay != null) tvPhaseDay.setText("Tag " + day + " von 28");
        if (tvEnergyLevel != null) tvEnergyLevel.setText(energy);
        if (tvReadiness != null) tvReadiness.setText(readiness);
        if (tvWorkoutRecommendation != null) tvWorkoutRecommendation.setText(recommendation);
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}