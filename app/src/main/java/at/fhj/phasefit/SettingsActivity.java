package at.fhj.phasefit;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;
import androidx.health.connect.client.PermissionController;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;
import java.util.Set;

public class SettingsActivity extends AppCompatActivity {

    private TextView tvSettingsName, tvSettingsAge, tvSettingsHeight, tvSettingsWeight, tvSettingsActivity;
    private TextView tvFitbitStatus;
    private MaterialButton btnSyncFitbit, btnEditProfile;
    private MaterialToolbar toolbar;
    private HealthConnectManager healthConnectManager;

    private final ActivityResultLauncher<Set<String>> requestPermissionLauncher =
            registerForActivityResult(
                    PermissionController.createRequestPermissionResultContract(),
                    grantedPermissions -> {
                        if (grantedPermissions.containsAll(HealthConnectManager.getRequiredPermissions())) {
                            syncFitbitData();
                        } else {
                            Toast.makeText(this, "Health Connect Berechtigungen verweigert.", Toast.LENGTH_SHORT).show();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        initViews();

        toolbar.setNavigationOnClickListener(v -> finish());

        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        tvSettingsName.setText(prefs.getString("user_name", "-"));
        tvSettingsAge.setText(prefs.getString("user_age", "-") + " Jahre");
        tvSettingsHeight.setText(prefs.getString("user_height", "-") + " cm");
        tvSettingsWeight.setText(prefs.getString("user_weight", "-") + " kg");
        tvSettingsActivity.setText(prefs.getString("user_activity_level", "-"));

        displayFitbitStatus();

        btnEditProfile.setOnClickListener(v -> {
            prefs.edit().putBoolean("onboarding_complete", false).apply();
            startActivity(new Intent(this, OnboardingActivity.class));
            finish();
        });

        healthConnectManager = new HealthConnectManager();
        btnSyncFitbit.setOnClickListener(v -> {
            if (!HealthConnectManager.isHealthConnectAvailable(this)) {
                Toast.makeText(this, "Health Connect ist auf diesem Gerät nicht verfügbar.", Toast.LENGTH_SHORT).show();
                return;
            }
            healthConnectManager.hasAllPermissions(this, granted -> {
                if (granted) {
                    syncFitbitData();
                } else {
                    requestPermissionLauncher.launch(HealthConnectManager.getRequiredPermissions());
                }
            });
        });
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbarSettings);
        tvSettingsName = findViewById(R.id.tvSettingsName);
        tvSettingsAge = findViewById(R.id.tvSettingsAge);
        tvSettingsHeight = findViewById(R.id.tvSettingsHeight);
        tvSettingsWeight = findViewById(R.id.tvSettingsWeight);
        tvSettingsActivity = findViewById(R.id.tvSettingsActivity);
        tvFitbitStatus = findViewById(R.id.tvFitbitStatus);
        btnSyncFitbit = findViewById(R.id.btnSyncFitbit);
        btnEditProfile = findViewById(R.id.btnEditProfile);
    }

    private void displayFitbitStatus() {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        float fitbitSleep = prefs.getFloat("fitbit_sleep_hours", 0.0f);
        long fitbitSteps = prefs.getLong("fitbit_steps", 0L);
        int fitbitHeartRate = prefs.getInt("fitbit_heart_rate", 0);

        if (fitbitSleep > 0.0f || fitbitSteps > 0L || fitbitHeartRate > 0) {
            tvFitbitStatus.setText(String.format(Locale.getDefault(),
                "Zuletzt synchronisiert:\nSchlaf: %.1fh | Schritte: %d | Puls: %d bpm",
                fitbitSleep, fitbitSteps, fitbitHeartRate));
        } else {
            tvFitbitStatus.setText("Nicht verbunden. Tippe unten auf Synchronisieren.");
        }
    }

    private void syncFitbitData() {
        tvFitbitStatus.setText("Lade Daten aus Health Connect...");
        healthConnectManager.fetchHealthData(this, new HealthConnectManager.HealthDataListener() {
            @Override
            public void onDataLoaded(double sleepHours, long steps, int avgHeartRate) {
                SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
                prefs.edit()
                        .putFloat("fitbit_sleep_hours", (float) sleepHours)
                        .putLong("fitbit_steps", steps)
                        .putInt("fitbit_heart_rate", avgHeartRate)
                        .apply();

                Toast.makeText(SettingsActivity.this, "Fitbit-Daten erfolgreich synchronisiert!", Toast.LENGTH_SHORT).show();
                displayFitbitStatus();
            }

            @Override
            public void onError(Exception exception) {
                tvFitbitStatus.setText("Fehler bei der Synchronisation.");
                Toast.makeText(SettingsActivity.this, "Synchronisationsfehler: " + exception.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
