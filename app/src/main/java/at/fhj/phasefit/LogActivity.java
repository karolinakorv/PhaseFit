package at.fhj.phasefit;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.Slider;

public class LogActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log);

        Slider sliderPain = findViewById(R.id.sliderPain);
        ChipGroup cgMood = findViewById(R.id.cgMood);
        ChipGroup cgEnergy = findViewById(R.id.cgEnergy);
        ChipGroup cgSymptoms = findViewById(R.id.cgSymptoms);
        Button btnSaveLog = findViewById(R.id.btnSaveLog);

        btnSaveLog.setOnClickListener(v -> {
            float painLevel = sliderPain.getValue();
            
            int moodId = cgMood.getCheckedChipId();
            String mood = moodId != -1 ? ((Chip) findViewById(moodId)).getText().toString() : "Keine Angabe";

            int energyId = cgEnergy.getCheckedChipId();
            String energy = energyId != -1 ? ((Chip) findViewById(energyId)).getText().toString() : "Keine Angabe";

            Toast.makeText(this, "Log gespeichert! Schmerz: " + painLevel + ", Stimmung: " + mood, Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}