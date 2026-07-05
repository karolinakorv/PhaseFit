package at.fhj.phasefit;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.health.connect.client.PermissionController;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;
import java.util.Set;

public class SettingsActivity extends BaseActivity {

    private TextView tvSettingsName, tvSettingsAge, tvSettingsHeight, tvSettingsWeight, tvSettingsActivity;
    private TextView tvFitbitStatus;
    private MaterialButton btnSyncFitbit, btnEditProfile, btnBackSettings;
    private MaterialToolbar toolbar;
    private HealthConnectManager healthConnectManager;

    private androidx.appcompat.widget.SwitchCompat switchDarkMode, switchVibration;
    private MaterialButton btnLangDe, btnLangEn;

    private final ActivityResultLauncher<Set<String>> requestPermissionLauncher =
            registerForActivityResult(
                    PermissionController.createRequestPermissionResultContract(),
                    grantedPermissions -> {
                        if (grantedPermissions.containsAll(HealthConnectManager.getRequiredPermissions())) {
                            syncFitbitData();
                        } else {
                            SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
                            String lang = prefs.getString("app_language", "de");
                            String errorMsg = lang.equals("en") ? "Health Connect permissions denied." : "Health Connect Berechtigungen verweigert.";
                            Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show();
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
        
        // Load and format profile strings dynamically
        String name = prefs.getString("user_name", "-");
        String age = prefs.getString("user_age", "-");
        String height = prefs.getString("user_height", "-");
        String weight = prefs.getString("user_weight", "-");
        String activityLevel = prefs.getString("user_activity_level", "-");

        String lang = prefs.getString("app_language", "de");
        boolean isEn = lang.equals("en");

        tvSettingsName.setText(name);
        tvSettingsAge.setText(age + Localizer.get(this, " Jahre"));
        tvSettingsHeight.setText(height + " cm");
        tvSettingsWeight.setText(weight + " kg");
        tvSettingsActivity.setText(Localizer.get(this, activityLevel));

        displayFitbitStatus();

        btnEditProfile.setOnClickListener(v -> {
            prefs.edit().putBoolean("onboarding_complete", false).apply();
            startActivity(new Intent(this, OnboardingActivity.class));
            finish();
        });

        btnBackSettings.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        healthConnectManager = new HealthConnectManager();
        btnSyncFitbit.setOnClickListener(v -> {
            if (!HealthConnectManager.isHealthConnectAvailable(this)) {
                String hcErr = isEn ? "Health Connect is not available on this device." : "Health Connect ist auf diesem Gerät nicht verfügbar.";
                Toast.makeText(this, hcErr, Toast.LENGTH_SHORT).show();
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

        // App settings controls setup
        switchDarkMode.setChecked(prefs.getBoolean("dark_mode", false));
        switchDarkMode.setText(Localizer.get(this, "Dunkelmodus"));
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("dark_mode", isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
            recreate();
        });

        switchVibration.setChecked(prefs.getBoolean("vibration_enabled", true));
        switchVibration.setText(Localizer.get(this, "Vibration bei Wiederholungen"));
        switchVibration.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("vibration_enabled", isChecked).apply();
        });

        int activeBg = androidx.core.content.ContextCompat.getColor(this, R.color.pastel_lavender);
        int inactiveBg = androidx.core.content.ContextCompat.getColor(this, R.color.white);
        int activeText = androidx.core.content.ContextCompat.getColor(this, R.color.white);
        int inactiveText = androidx.core.content.ContextCompat.getColor(this, R.color.pastel_lavender);

        if (lang.equals("en")) {
            btnLangEn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(activeBg));
            btnLangEn.setTextColor(activeText);
            btnLangDe.setBackgroundTintList(android.content.res.ColorStateList.valueOf(inactiveBg));
            btnLangDe.setTextColor(inactiveText);
        } else {
            btnLangDe.setBackgroundTintList(android.content.res.ColorStateList.valueOf(activeBg));
            btnLangDe.setTextColor(activeText);
            btnLangEn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(inactiveBg));
            btnLangEn.setTextColor(inactiveText);
        }

        btnLangDe.setOnClickListener(v -> {
            prefs.edit().putString("app_language", "de").apply();
            restartApp();
        });

        btnLangEn.setOnClickListener(v -> {
            prefs.edit().putString("app_language", "en").apply();
            restartApp();
        });
    }

    private void initViews() {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        toolbar = findViewById(R.id.toolbarSettings);
        toolbar.setTitle(isEn ? "Profile & Fitbit" : "Profil & Fitbit");

        tvSettingsName = findViewById(R.id.tvSettingsName);
        tvSettingsAge = findViewById(R.id.tvSettingsAge);
        tvSettingsHeight = findViewById(R.id.tvSettingsHeight);
        tvSettingsWeight = findViewById(R.id.tvSettingsWeight);
        tvSettingsActivity = findViewById(R.id.tvSettingsActivity);
        tvFitbitStatus = findViewById(R.id.tvFitbitStatus);

        TextView tvProfileHeader = findViewById(R.id.tvProfileHeader);
        tvProfileHeader.setText(isEn ? "Your Profile Data" : "Deine Profildaten");

        ((TextView)findViewById(R.id.tvNameLabel)).setText(isEn ? "Name:" : "Name:");
        ((TextView)findViewById(R.id.tvAgeLabel)).setText(isEn ? "Age:" : "Alter:");
        ((TextView)findViewById(R.id.tvHeightLabel)).setText(isEn ? "Height:" : "Größe:");
        ((TextView)findViewById(R.id.tvWeightLabel)).setText(isEn ? "Weight:" : "Gewicht:");
        ((TextView)findViewById(R.id.tvActivityLabel)).setText(isEn ? "Activity:" : "Aktivität:");

        btnSyncFitbit = findViewById(R.id.btnSyncFitbit);
        btnSyncFitbit.setText(isEn ? "Sync Now" : "Jetzt synchronisieren");

        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnEditProfile.setText(isEn ? "Edit Profile" : "Profil bearbeiten");

        btnBackSettings = findViewById(R.id.btnBackSettings);
        btnBackSettings.setText(Localizer.get(this, "Zurück"));

        TextView tvAppSettingsHeader = findViewById(R.id.tvAppSettingsHeader);
        tvAppSettingsHeader.setText(isEn ? "App Settings" : "App-Einstellungen");

        switchDarkMode = findViewById(R.id.switchDarkMode);
        switchVibration = findViewById(R.id.switchVibration);

        TextView tvFitbitHeader = findViewById(R.id.tvFitbitHeader);
        tvFitbitHeader.setText(isEn ? "Fitbit Smartwatch Data" : "Fitbit Smartwatch-Daten");

        btnLangDe = findViewById(R.id.btnLangDe);
        btnLangEn = findViewById(R.id.btnLangEn);
    }

    private void displayFitbitStatus() {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        float fitbitSleep = prefs.getFloat("fitbit_sleep_hours", 0.0f);
        long fitbitSteps = prefs.getLong("fitbit_steps", 0L);
        int fitbitHeartRate = prefs.getInt("fitbit_heart_rate", 0);

        String lang = prefs.getString("app_language", "de");
        boolean isEn = lang.equals("en");

        if (fitbitSleep > 0.0f || fitbitSteps > 0L || fitbitHeartRate > 0) {
            String format = isEn
                ? "Last synced:\nSleep: %.1fh | Steps: %d | HR: %d bpm"
                : "Zuletzt synchronisiert:\nSchlaf: %.1fh | Schritte: %d | Puls: %d bpm";
            tvFitbitStatus.setText(String.format(Locale.getDefault(), format, fitbitSleep, fitbitSteps, fitbitHeartRate));
        } else {
            String defaultText = isEn
                ? "Not connected. Tap Sync below."
                : "Nicht verbunden. Tippe unten auf Synchronisieren.";
            tvFitbitStatus.setText(defaultText);
        }
    }

    private void syncFitbitData() {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        String lang = prefs.getString("app_language", "de");
        boolean isEn = lang.equals("en");

        tvFitbitStatus.setText(isEn ? "Loading Health Connect data..." : "Lade Daten aus Health Connect...");
        healthConnectManager.fetchHealthData(this, new HealthConnectManager.HealthDataListener() {
            @Override
            public void onDataLoaded(double sleepHours, long steps, int avgHeartRate) {
                prefs.edit()
                        .putFloat("fitbit_sleep_hours", (float) sleepHours)
                        .putLong("fitbit_steps", steps)
                        .putInt("fitbit_heart_rate", avgHeartRate)
                        .apply();

                String success = isEn ? "Fitbit data synced successfully!" : "Fitbit-Daten erfolgreich synchronisiert!";
                Toast.makeText(SettingsActivity.this, success, Toast.LENGTH_SHORT).show();
                displayFitbitStatus();
            }

            @Override
            public void onError(Exception exception) {
                tvFitbitStatus.setText(isEn ? "Sync failed." : "Fehler bei der Synchronisation.");
                String err = isEn ? "Sync error: " : "Synchronisationsfehler: ";
                Toast.makeText(SettingsActivity.this, err + exception.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void restartApp() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
