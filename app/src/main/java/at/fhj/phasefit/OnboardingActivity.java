package at.fhj.phasefit;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

public class OnboardingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        TextInputEditText etAge = findViewById(R.id.etAge);
        TextInputEditText etHeight = findViewById(R.id.etHeight);
        TextInputEditText etWeight = findViewById(R.id.etWeight);
        Button btnContinue = findViewById(R.id.btnContinue);

        btnContinue.setOnClickListener(v -> {
            // In a real app, we would save these values to SharedPreferences or a database
            String age = etAge.getText().toString();
            String height = etHeight.getText().toString();
            String weight = etWeight.getText().toString();

            if (!age.isEmpty() && !height.isEmpty() && !weight.isEmpty()) {
                startActivity(new Intent(OnboardingActivity.this, MainActivity.class));
                finish();
            }
        });
    }
}