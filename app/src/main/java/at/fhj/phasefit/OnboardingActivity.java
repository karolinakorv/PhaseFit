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
            String age = etAge.getText().toString().trim();
            String height = etHeight.getText().toString().trim();
            String weight = etWeight.getText().toString().trim();
            String activity = actvActivity.getText().toString().trim();

            if (!name.isEmpty() && !age.isEmpty() && !height.isEmpty() && !weight.isEmpty() && !activity.isEmpty()) {
                // Save values
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("user_name", name);
                editor.putString("user_age", age);
                editor.putString("user_height", height);
                editor.putString("user_weight", weight);
                editor.putString("user_activity_level", activity);
                editor.putBoolean("onboarding_complete", true);
                editor.apply();

                startActivity(new Intent(OnboardingActivity.this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Bitte fülle alle Felder aus!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}