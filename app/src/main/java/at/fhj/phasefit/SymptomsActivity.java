package at.fhj.phasefit;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SymptomsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_symptoms);

        ChipGroup cgSymptomsList = findViewById(R.id.cgSymptomsList);
        Button btnSaveSymptoms = findViewById(R.id.btnSaveSymptoms);
        Button btnBack = findViewById(R.id.btnBackSymptoms);

        List<String> symptoms = Arrays.asList(
                "Abgeschlagenheit", "Akne", "Angstgefühle", "Blähungen", "Brustspannen",
                "Durchfall", "Empfindlichkeit", "Fressattacken", "Gereiztheit",
                "Heißhunger", "Kopfschmerzen", "Konzentrationsmangel", "Krämpfe",
                "Lustlosigkeit", "Müdigkeit", "Nervosität", "Rückenschmerzen",
                "Schlafstörungen", "Stimmungsschwankungen", "Traurigkeit", "Übelkeit",
                "Verstopfung", "Wassereinlagerungen"
        );

        Collections.sort(symptoms);

        for (String symptom : symptoms) {
            Chip chip = new Chip(this);
            chip.setText(symptom);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.background_white);
            chip.setChipStrokeColorResource(R.color.baby_pink);
            chip.setChipStrokeWidth(2f);
            cgSymptomsList.addView(chip);
        }

        btnSaveSymptoms.setOnClickListener(v -> {
            Toast.makeText(this, "Symptome gespeichert! 🌸", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnBack.setOnClickListener(v -> finish());
    }
}