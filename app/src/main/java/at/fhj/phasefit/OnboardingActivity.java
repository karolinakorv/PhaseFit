package at.fhj.phasefit;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.UserEntry;

public class OnboardingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Check if onboarding is already done
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        if (prefs.getBoolean("onboarding_complete", false)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_onboarding);

        TextInputEditText etName = findViewById(R.id.etName);
        TextInputEditText etAge = findViewById(R.id.etAge);
        TextInputEditText etHeight = findViewById(R.id.etHeight);
        TextInputEditText etWeight = findViewById(R.id.etWeight);
        AutoCompleteTextView actvActivity = findViewById(R.id.actvActivity);
        Button btnContinue = findViewById(R.id.btnContinue);

        // Setup Activity Level Dropdown
        String[] activityLevels = {
                "Ich mache nie Sport",
                "1-2 mal pro Woche",
                "3-4 mal pro Woche",
                "5-6 mal pro Woche",
                "Jeden Tag"
        };
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_dropdown_item_1line, activityLevels);
        actvActivity.setAdapter(adapter);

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

                    // Save to Room Database
                    AppDatabase db = AppDatabase.getInstance(this);
                    UserEntry user = new UserEntry(name, age, height, weight, activity);
                    db.userDao().insertOrUpdate(user);

                    // Mark onboarding complete in SharedPreferences (still useful for quick check)
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putBoolean("onboarding_complete", true);
                    editor.apply();

                    startActivity(new Intent(OnboardingActivity.this, MainActivity.class));
                    finish();
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Bitte gib gültige Zahlen ein!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Bitte fülle alle Felder aus!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}