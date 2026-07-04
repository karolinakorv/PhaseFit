package at.fhj.phasefit;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.UserEntry;

public class OnboardingActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        if (prefs.getBoolean("onboarding_complete", false)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_onboarding);

        boolean isEn = prefs.getString("app_language", "de").equals("en");

        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvSubtitle = findViewById(R.id.tvSubtitle);
        TextView tvActivityTitle = findViewById(R.id.tvActivityTitle);
        TextInputEditText etName = findViewById(R.id.etName);
        TextInputEditText etAge = findViewById(R.id.etAge);
        TextInputEditText etHeight = findViewById(R.id.etHeight);
        TextInputEditText etWeight = findViewById(R.id.etWeight);
        AutoCompleteTextView actvActivity = findViewById(R.id.actvActivity);
        Button btnContinue = findViewById(R.id.btnContinue);

        TextInputLayout tilName = findViewById(R.id.tilName);
        TextInputLayout tilAge = findViewById(R.id.tilAge);
        TextInputLayout tilHeight = findViewById(R.id.tilHeight);
        TextInputLayout tilWeight = findViewById(R.id.tilWeight);
        TextInputLayout tilActivity = findViewById(R.id.tilActivity);

        // Localize Static Text
        tvTitle.setText(isEn ? "Welcome to PhaseFit" : "Willkommen bei PhaseFit");
        tvSubtitle.setText(isEn ? "Tell us a bit about yourself" : "Erzähl uns ein bisschen über dich");
        tvActivityTitle.setText(isEn ? "How often do you do sports?" : "Wie oft trainierst du?");
        btnContinue.setText(isEn ? "Continue" : "Weiter");

        tilName.setHint(isEn ? "Your Name" : "Dein Name");
        tilAge.setHint(isEn ? "Age" : "Alter");
        tilHeight.setHint(isEn ? "Height (cm)" : "Größe (cm)");
        tilWeight.setHint(isEn ? "Weight (kg)" : "Gewicht (kg)");
        tilActivity.setHint(isEn ? "Select activity level" : "Aktivitätslevel wählen");
        actvActivity.setHint(null); // Clear hint from ACTV to avoid overlap issues with TIL

        // Setup Activity Level Dropdown
        String[] activityLevels = isEn ? new String[]{
                "No Activity",
                "1-2 times a week",
                "3-4 times a week",
                "5-6 times a week",
                "Daily"
        } : new String[]{
                "Keine Aktivität",
                "1-2 mal pro Woche",
                "3-4 mal pro Woche",
                "5-6 mal pro Woche",
                "Täglich"
        };
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_dropdown_item_1line, activityLevels);
        actvActivity.setAdapter(adapter);

        // Pre-fill fields if data exists (e.g. after logout)
        etName.setText(prefs.getString("user_name", ""));
        etAge.setText(prefs.getString("user_age", ""));
        etHeight.setText(prefs.getString("user_height", ""));
        etWeight.setText(prefs.getString("user_weight", ""));
        
        String savedActivity = prefs.getString("user_activity_level", "");
        // Map saved level if language has changed
        if (!savedActivity.isEmpty()) {
            if (isEn && savedActivity.equals("Keine Aktivität")) savedActivity = "No Activity";
            else if (isEn && savedActivity.equals("1-2 mal pro Woche")) savedActivity = "1-2 times a week";
            else if (isEn && savedActivity.equals("3-4 mal pro Woche")) savedActivity = "3-4 times a week";
            else if (isEn && savedActivity.equals("5-6 mal pro Woche")) savedActivity = "5-6 times a week";
            else if (isEn && savedActivity.equals("Täglich")) savedActivity = "Daily";
            else if (!isEn && savedActivity.equals("No Activity")) savedActivity = "Keine Aktivität";
            else if (!isEn && savedActivity.equals("1-2 times a week")) savedActivity = "1-2 mal pro Woche";
            else if (!isEn && savedActivity.equals("3-4 times a week")) savedActivity = "3-4 mal pro Woche";
            else if (!isEn && savedActivity.equals("5-6 times a week")) savedActivity = "5-6 mal pro Woche";
            else if (!isEn && savedActivity.equals("Daily")) savedActivity = "Täglich";
        }
        actvActivity.setText(savedActivity, false);

        btnContinue.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String ageStr = etAge.getText().toString().trim();
            String heightStr = etHeight.getText().toString().trim();
            String weightStr = etWeight.getText().toString().trim();
            String activity = actvActivity.getText().toString().trim();

            if (!name.isEmpty() && !ageStr.isEmpty() && !heightStr.isEmpty() && !weightStr.isEmpty() && !activity.isEmpty()) {
                try {
                    int age = Integer.parseInt(ageStr);
                    float height = Float.parseFloat(heightStr);
                    float weight = Float.parseFloat(weightStr);

                    // Check if user changed
                    String oldName = prefs.getString("user_name", "");
                    String oldAge = prefs.getString("user_age", "");
                    String oldHeight = prefs.getString("user_height", "");
                    String oldWeight = prefs.getString("user_weight", "");
                    String oldActivity = prefs.getString("user_activity_level", "");

                    boolean dataChanged = !name.equalsIgnoreCase(oldName) ||
                                         !ageStr.equals(oldAge) ||
                                         !heightStr.equals(oldHeight) ||
                                         !weightStr.equals(oldWeight) ||
                                         !activity.equals(oldActivity);

                    if (dataChanged && !oldName.isEmpty()) {
                        // Delete old data from database because it's a new/different user
                        new Thread(() -> {
                            AppDatabase.getInstance(OnboardingActivity.this).clearAllTables();
                        }).start();
                        Toast.makeText(this, isEn ? "New user detected. Old data cleared." : "Neuer Benutzer erkannt. Alte Daten gelöscht.", Toast.LENGTH_SHORT).show();
                    }

                    // Save to Room Database
                    AppDatabase db = AppDatabase.getInstance(this);
                    UserEntry user = new UserEntry(name, age, height, weight, activity);
                    db.userDao().insertOrUpdate(user);

                    // Save new values to SharedPreferences
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("user_name", name);
                    editor.putString("user_age", ageStr);
                    editor.putString("user_height", heightStr);
                    editor.putString("user_weight", weightStr);
                    editor.putString("user_activity_level", activity);
                    editor.putBoolean("onboarding_complete", true);
                    editor.apply();

                    startActivity(new Intent(OnboardingActivity.this, MainActivity.class));
                    finish();
                } catch (NumberFormatException e) {
                    Toast.makeText(this, isEn ? "Please enter valid numbers!" : "Bitte gib gültige Zahlen ein!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, isEn ? "Please fill all fields!" : "Bitte fülle alle Felder aus!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}