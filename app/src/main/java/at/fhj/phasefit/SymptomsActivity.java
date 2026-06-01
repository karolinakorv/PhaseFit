package at.fhj.phasefit;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.Slider;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.SymptomEntry;

public class SymptomsActivity extends AppCompatActivity {

    private int currentPainLevel = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_symptoms);

        ChipGroup cgSymptomsList = findViewById(R.id.cgSymptomsList);
        Button btnSaveSymptoms = findViewById(R.id.btnSaveSymptoms);
        Button btnBack = findViewById(R.id.btnBackSymptoms);
        Slider sliderPain = findViewById(R.id.sliderPainMain);

        // Load existing pain level from Database
        AppDatabase db = AppDatabase.getInstance(this);
        currentPainLevel = db.symptomDao().getLatestPainLevel();
        sliderPain.setValue(currentPainLevel);

        sliderPain.addOnChangeListener((slider, value, fromUser) -> {
            currentPainLevel = (int) value;
        });

        List<String> symptoms = Arrays.asList(
                "Abgeschlagenheit", "Akne", "Angstgefühle", "Blähungen", "Brustspannen",
                "Durchfall", "Empfindlichkeit", "Fressattacken", "Gereiztheit",
                "Heißhunger", "Kopfschmerzen", "Konzentrationsmangel", "Krämpfe",
                "Lustlosigkeit", "Müdigkeit", "Nervosität", "Rückenschmerzen",
                "Schlafstörungen", "Stimmungsschwankungen", "Traurigkeit", "Übelkeit",
                "Verstopfung", "Wassereinlagerungen", "Schmerzen"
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
            
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked && (symptom.equals("Schmerzen") || symptom.equals("Krämpfe") || symptom.equals("Rückenschmerzen"))) {
                    Toast.makeText(this, "Bitte gib oben dein Schmerzlevel an", Toast.LENGTH_SHORT).show();
                }
            });
            
            cgSymptomsList.addView(chip);
        }

        btnSaveSymptoms.setOnClickListener(v -> {
            long now = System.currentTimeMillis();
            
            int count = 0;
            for (int i = 0; i < cgSymptomsList.getChildCount(); i++) {
                Chip chip = (Chip) cgSymptomsList.getChildAt(i);
                if (chip.isChecked()) {
                    db.symptomDao().insert(new SymptomEntry(now, chip.getText().toString(), currentPainLevel));
                    count++;
                }
            }

            // If no chip is selected but pain level is set, save a generic entry
            if (count == 0 && currentPainLevel > 0) {
                db.symptomDao().insert(new SymptomEntry(now, "Generelles Unwohlsein", currentPainLevel));
                count++;
            }

            if (count > 0) {
                Toast.makeText(this, "Daten in Room gespeichert! 🌸", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Bitte wähle etwas aus!", Toast.LENGTH_SHORT).show();
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }
}