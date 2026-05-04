package at.fhj.phasefit;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.SymptomEntry;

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

        ColorStateList backgroundStates = ContextCompat.getColorStateList(this, R.color.chip_background_selector);
        ColorStateList textStates = ContextCompat.getColorStateList(this, R.color.chip_text_selector);

        for (String symptom : symptoms) {
            Chip chip = new Chip(this);
            chip.setText(symptom);
            chip.setCheckable(true);
            chip.setChipBackgroundColor(backgroundStates);
            chip.setTextColor(textStates);
            chip.setChipStrokeColorResource(R.color.baby_pink);
            chip.setChipStrokeWidth(2f);
            cgSymptomsList.addView(chip);
        }

        btnSaveSymptoms.setOnClickListener(v -> {
            AppDatabase db = AppDatabase.getInstance(this);
            long now = System.currentTimeMillis();
            int count = 0;

            for (int i = 0; i < cgSymptomsList.getChildCount(); i++) {
                Chip chip = (Chip) cgSymptomsList.getChildAt(i);
                if (chip.isChecked()) {
                    db.symptomDao().insert(new SymptomEntry(now, chip.getText().toString()));
                    count++;
                }
            }

            if (count > 0) {
                Toast.makeText(this, count + " Symptome gespeichert! 🌸", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Bitte wähle mindestens ein Symptom aus!", Toast.LENGTH_SHORT).show();
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }
}